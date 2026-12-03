package server;
import java.io.IOException;
import java.lang.*;
import java.net.*;
import java.util.concurrent.Semaphore;

public class Server {
    private static final int port = 3200;
    private ServerSocket server;
    private UserManager userManager;
    private static final int MAX_CLIENTS = 50;
    private final Semaphore clientSlots ;
    private boolean running;

    public Server() {
        clientSlots = new Semaphore(MAX_CLIENTS);
        userManager = new UserManager();
    }

    public void start() {
        try {
            running = true;
            server = new ServerSocket(port);
            System.out.println("Started the server");
            while (running) {
                Socket client = server.accept();
                if (clientSlots.tryAcquire()) {
                    // Handle the client
                    ClientHandler handler = new ClientHandler(client, userManager, clientSlots);
                    Thread thread = new Thread(handler);
                    thread.start();
                } else {
                    System.out.println("Maximum client limit reached. Rejecting connection from " + client.getInetAddress());
                    client.close();
                }
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("Server error: " + e.getMessage());
            }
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