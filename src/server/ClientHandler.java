package server;
import common.Message;
import common.MessageType;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private DataInputStream input;
    private DataOutputStream output;
    private UserManager userManager;
    private String username;
    private boolean running;
    private boolean connected;
    private boolean disconnected;

    public ClientHandler(Socket socket, UserManager userManager) {
        this.clientSocket = socket;
        this.userManager = userManager;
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
                        break;
                    
                    case RECEIVE_MESSAGE:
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
                }
                System.out.println("Message type: " + type);
            }
        } catch(IOException e) {
            System.out.println("Reading message error: " + e);
        } finally {
            disconnect();
        }
    }

    public synchronized void sendMessage(Message message) {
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
                    output.writeInt(userManager.getOnlineUserCount());
                    for (String user : userManager.getOnlineUsers()) {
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
            }
            output.flush();
        } catch (IOException e) {
            System.out.println("Error sending message: " + e);
        }
    }

    public synchronized void disconnect() {
        if (disconnected) {
            return;
        }

        disconnected = true;
        running = false;
        connected = false;
        if (username != null) {
            String disconnectedUsername = username;

            if (userManager.removeUser(disconnectedUsername, this)) {
                userManager.broadcastUserLeft(disconnectedUsername);
            }

            username = null;
        }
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

    public String getUsername() {
        return username;
    }
}