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

    public ClientHandler(Socket socket, UserManager userManager) {
        this.clientSocket = socket;
        this.userManager = userManager;
        try {
            this.input = new DataInputStream(clientSocket.getInputStream());
        } catch (IOException e) {
            System.err.println("DataInputStream error: " + e);
        }

        try {
            this.output = new DataOutputStream(clientSocket.getOutputStream());
        } catch (IOException e) {
            System.err.println("DataOutputStream error: " + e);
        }
    }

    @Override 
    public void run() {
        running = true;
        try {
            while (running) {
                MessageType type = MessageType.valueOf(input.readUTF());
                switch (type) {
                    case LOGIN:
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

    public void sendMessage(Message message) {
        try (
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))
        ) {
            bw.write(message.getContent());
            bw.flush();
            bw.close();
        } catch (Exception e) {
            System.out.println("Error sending message");
        }
    }

    public void disconnect() {

    }
}