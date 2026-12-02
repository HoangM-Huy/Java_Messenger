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
                            output.writeUTF(MessageType.LOGIN_FAILURE.name());
                            output.writeUTF("Username cannot be empty. Please enter a valid username.");
                        } else if (this.username != null) {
                            output.writeUTF(MessageType.LOGIN_FAILURE.name());
                            output.writeUTF("You are already logged in.");
                        } else if (userManager.registerUser(username, this)) {
                            this.username = username;
                            output.writeUTF(MessageType.LOGIN_SUCCESS.name());
                        } else {
                            output.writeUTF(MessageType.LOGIN_FAILURE.name());
                            output.writeUTF("Username already taken. Please choose another one.");
                        }
                        output.flush();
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
            output.writeUTF(message.getContent());
            output.flush();
        } catch (Exception e) {
            System.out.println("Error sending message");
        }
    }

    public synchronized void disconnect() {
        running = false;
        connected = false;
        if (username != null) {
            userManager.removeUser(username, this);
            System.out.println("User " + username + " disconnected.");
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
}