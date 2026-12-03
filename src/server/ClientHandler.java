package server;
import common.Message;
import common.MessageType;
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.concurrent.Semaphore;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private DataInputStream input;
    private DataOutputStream output;
    private UserManager userManager;
    private volatile String username;
    private boolean running;
    private boolean connected;
    private boolean disconnected;
    private final Semaphore clientSlots;

    public ClientHandler(Socket socket, UserManager userManager, Semaphore clientSlots) {
        this.clientSocket = socket;
        this.userManager = userManager;
        this.clientSlots = clientSlots;
        try {
            this.input = new DataInputStream(clientSocket.getInputStream());
            this.output = new DataOutputStream(clientSocket.getOutputStream());
            connected = true;
        } catch (IOException e) {
            System.err.println("DataStream error: " + e);
            this.disconnect();
        }
    }

    @Override 
    public void run() {
        if (!connected) {
            return;
        }

        running = true;
        try {
            while (running) {
                try {
                    MessageType type = MessageType.valueOf(input.readUTF());
                    switch (type) {
                        case LOGIN:
                            String username = input.readUTF().trim();

                            if (username.isBlank()) {
                                sendMessage(new Message(
                                    MessageType.LOGIN_FAILURE, null, null,
                                    "Username cannot be empty. Please enter a valid username.", null
                                ));
                            } else if (this.username != null) {
                                sendMessage(new Message(
                                    MessageType.LOGIN_FAILURE, null, null,
                                    "You are already logged in.", null
                                ));
                            } else if (userManager.registerUser(username, this)) {
                                this.username = username;
                                sendMessage(new Message(MessageType.LOGIN_SUCCESS, null, null, null, null));
                                userManager.broadcastUserList(this);
                                userManager.broadcastUserJoined(this.username);
                            } else {
                                sendMessage(new Message(
                                    MessageType.LOGIN_FAILURE, null, null,
                                    "Username already taken.", null
                                ));
                            }

                            break;

                        case LOGIN_SUCCESS:
                            break;

                        case LOGIN_FAILURE:
                            break;

                        case SEND_MESSAGE:
                            if (this.username != null) {
                                String receiver = input.readUTF();
                                String content = input.readUTF();

                                if (receiver.isBlank()) {
                                    userManager.broadcastMessage(this.username, content);
                                } else {
                                    if (!userManager.sendDirectMessage(this.username, receiver, content)) {
                                        sendMessage(new Message(
                                            MessageType.MESSAGE_ERROR, null, null,
                                            "Recipient is not online.", null
                                        ));
                                    }
                                }
                            } else {
                                disconnect();
                            }
                            break;
                        
                        case RECEIVE_MESSAGE:
                            break;

                        case MESSAGE_ERROR:
                            break;

                        case USER_LIST:
                            break;

                        case USER_JOINED:
                            break;

                        case USER_LEFT:
                            break;

                        case DISCONNECT:
                            running = false;
                            break;

                        default:
                            System.out.println("Unexpected message type from client: " + type);
                            disconnect();
                            running = false;
                            break;
                    }
                    System.out.println("Message type: " + type);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid message type received: " + e);
                    disconnect();
                    break;
                }
                
            }
        } catch(IOException e) {
            System.out.println("Reading message error: " + e);
        } finally {
            disconnect();
        }
    }

    public synchronized void sendMessage(Message message) {
        if (disconnected || output == null || clientSocket.isClosed()) {
            return;
        }
        try {
            output.writeUTF(message.getMessageType().name());
            MessageType type = message.getMessageType();
            switch(type) {
                case LOGIN_SUCCESS:
                    break;

                case LOGIN_FAILURE:
                    output.writeUTF(message.getContent());
                    break;

                case USER_LIST:
                    List<String> users = message.getOnlineUsers();
                    output.writeInt(users.size());

                    for (String user : users) {
                        output.writeUTF(user);
                    }
                    break;

                case USER_JOINED:
                    output.writeUTF(message.getSender());
                    break;

                case USER_LEFT:
                    output.writeUTF(message.getSender());
                    break;

                case RECEIVE_MESSAGE:
                    output.writeUTF(message.getSender());
                    output.writeUTF(message.getContent());
                    break;

                case MESSAGE_ERROR:
                    output.writeUTF(message.getContent());
                    break;
            }
            output.flush();
        } catch (IOException e) {
            System.out.println("Error sending message: " + e);
        }
    }

    public void disconnect() {
        String disconnectedUsername;

        synchronized (this) {
            if (disconnected) {
                return;
            }

            disconnected = true;
            running = false;
            connected = false;
            disconnectedUsername = username;
            username = null;
        }  

        if (disconnectedUsername != null) {
            if (userManager.removeUser(disconnectedUsername, this)) {
                userManager.broadcastUserLeft(disconnectedUsername);
            }
        }

        synchronized (this) {
            try {
                if (input != null) input.close();
            } catch (IOException e) {
                System.err.println("Error closing resources: " + e);
            }

            try {
                if (output != null) output.close();
            } catch (IOException e) {
                System.err.println("Error closing resources: " + e);
            }
            
            try {
                if (clientSocket != null && !clientSocket.isClosed()) clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing resources: " + e);
            }
        }
        clientSlots.release();
    }

    public String getUsername() {
        return username;
    }
}