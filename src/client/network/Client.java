package client.network;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class Client {
    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private boolean connected;
    private Thread listenerThread;

    public Client() {

    }

    public void connect(String host, int port) {

    }

    public void login(String username) {

    }

    public void sendMessage(String receiver, String content) {

    }

    private void listen() {

    }

    public void disconnect() {

    }
}