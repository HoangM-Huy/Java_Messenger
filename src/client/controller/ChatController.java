package client.controller;

import client.model.*;
import client.network.Client;
import client.network.ClientListener;
import client.view.*;
import java.util.List;
import javax.swing.*;

public class ChatController implements ClientListener {

    private Client client;
    private User selectedUser;
    private Login loginView;
    private Chat chatView;
    private String currentUsername;
    

    public ChatController() {
        client = new Client();
        client.setListener(this);

        loginView = new Login();
        chatView = new Chat();

        initializeLogin();
        initializeChat();

        loginView.setVisible(true);
    }

    public void connectToServer(String name) {
        currentUsername = name;
        if (client.connect("localhost", 3200)) {
            client.startListening();
            client.login(name);
        } else {
            JOptionPane.showMessageDialog(
                loginView,
                "Unable to connect to the server. Please check whether the server is running.",
                "Connection Failed",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void sendMessage(String receiver, String content) {
        if (receiver == null || content == null || content.isBlank()) {
            return;
        }

        boolean sent = client.sendMessage(receiver, content);

        if (sent) {
            String recipient = receiver.isBlank() ? "Everyone" : receiver;

            chatView.addMessage(new ChatMessage("You → " + recipient, content, true));
        }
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
        SwingUtilities.invokeLater(() -> {
            loginView.setVisible(false);
            chatView.setVisible(true);
        });
        chatView.setUsername(currentUsername);
    }

    @Override 
    public void onLoginFailure(String reason) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                loginView,
                reason,
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            );
        });
    }

    @Override 
    public void onUserListReceived(List<String> users) {
        SwingUtilities.invokeLater(() -> {
            chatView.getOnlineUsersModel().clear();
            chatView.getOfflineUsersModel().clear();

            for (String user : users) {
                if (user.equals(currentUsername)) {
                    continue;
                }
                chatView.getOnlineUsersModel().addElement(user);
            }
        });
    }

    @Override 
    public void onUserJoined(String username) {
        SwingUtilities.invokeLater(() -> {
            chatView.getOfflineUsersModel().removeElement(username);

            if (!chatView.getOnlineUsersModel().contains(username)
                    && !username.equals(currentUsername)) {
                chatView.getOnlineUsersModel().addElement(username);
            }
        });
    }

    @Override 
    public void onUserLeft(String username) {
        SwingUtilities.invokeLater(() -> {
            chatView.getOnlineUsersModel().removeElement(username);

            if (!chatView.getOfflineUsersModel().contains(username)) {
                chatView.getOfflineUsersModel().addElement(username);
            }

            if (selectedUser != null
                    && selectedUser.getUsername().equals(username)) {
                selectedUser = null;
                chatView.getOnlineUsersList().clearSelection();
            }
        });
    }

    @Override
    public void onMessageReceived(String sender, String content) {
        SwingUtilities.invokeLater(() -> {
            chatView.addMessage(
                new ChatMessage(sender, content, false)
            );
        });
    }

    @Override 
    public void onMessageError(String error) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                chatView,
                error,
                "Message Error",
                JOptionPane.ERROR_MESSAGE
            );
        });
    }

    @Override
    public void onDisconnected() {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                chatView,
                "Disconnected from the server.",
                "Disconnected",
                JOptionPane.WARNING_MESSAGE
            );
        });
    }

    private void initializeLogin() {
        loginView.getLoginButton().addActionListener(e -> {
        String username = loginView.getUsernameField().getText().trim();

        if (username.isBlank()) {
            JOptionPane.showMessageDialog(loginView, "Please enter a username.");
            return;
        }

        connectToServer(username);
    });
    }

    private void initializeChat() {
        chatView.getOnlineUsersList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String username = chatView.getOnlineUsersList().getSelectedValue();

                if (username != null) {
                    selectUser(new User(username));
                }
            }
        });

        chatView.getSendButton().addActionListener(e -> {
            if (selectedUser == null) {
                JOptionPane.showMessageDialog(
                    chatView,
                    "Please select an online user."
                );
                return;
            }

            String content = chatView.getMessageField().getText().trim();

            if (content.isBlank()) {
                return;
            }

            sendMessage(selectedUser.getUsername(), content);
            chatView.getMessageField().setText("");
        });

        chatView.getBroadcastButton().addActionListener(e -> {
            String content = chatView.getMessageField().getText().trim();

            if (content.isBlank()) {
                return;
            }

            sendMessage("", content);
            chatView.getMessageField().setText("");
        });
    }
}