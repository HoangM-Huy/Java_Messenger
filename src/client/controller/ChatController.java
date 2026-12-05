package client.controller;

import client.model.*;
import client.network.Client;
import client.network.ClientListener;
import java.util.List;

public class ChatController implements ClientListener {

    private Client client;
    private User selectedUser;

    public ChatController() {
        client = new Client();
        client.setListener(this);
    }

    public void connectToServer(String name) {
        if (client.connect("localhost", 3200)) {
            client.startListening();
            client.login(name);
        } else {
            System.err.println("Failed to connect to the server.");
        }
    }

    public void sendMessage(String receiver, String content) {
        if (receiver == null || content == null || content.isBlank()) {
            return;
        }

        client.sendMessage(receiver, content);
    }

    public void selectUser(User user) {
        selectedUser = user;
    }

    public void disconnect() {
        client.disconnect();
    }

    // ClientListener callbacks
    @Override
    public void onLoginSuccess() {
        
    }

    @Override
    public void onLoginFailure(String reason) {

    }

    @Override
    public void onUserListReceived(List<String> users) {

    }

    @Override
    public void onUserJoined(String username) {

    }

    @Override
    public void onUserLeft(String username) {

    }

    @Override
    public void onMessageReceived(String sender, String content) {

    }

    @Override
    public void onMessageError(String error) {

    }

    @Override
    public void onDisconnected() {

    }
}