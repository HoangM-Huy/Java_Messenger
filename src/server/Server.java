package server;
import java.io.IOException;
import java.net.*;
import java.lang.*;
import server.ClientHandler;

public class Server {
    private static final int port = 3200;
    private ServerSocket server;
    private int max_clients;
    private UserManager userManager;
    private boolean running;

    public Server() {
        max_clients = 50;
        userManager = new UserManager();
    }

    public void start() {
        try {
            running = true;
            server = new ServerSocket(port);
            while (running) {
                Socket client = server.accept();
                ClientHandler handler = new ClientHandler(client, userManager);
                Thread thread = new Thread(handler);
                thread.start();
            }

            System.out.println("Started the server");
        } catch (IOException e) {
            System.err.println("Error starting the server");
        }
    }

    public void stop() {
        try {
            if (running) {
                running = false;
                server.close();
            }
            System.out.println("Stopped the server");
        } catch (IOException e) {
            if (running) {
                System.err.println("Server error: " + e.getMessage());
            }
        }
    }
    public static void main(String[] args) {
        Server server = new Server();
        server.start();
        //server.stop();
    }
}