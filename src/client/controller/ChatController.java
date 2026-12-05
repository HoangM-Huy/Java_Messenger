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
            System.err.println("Failed to connect to the server.");
        }
    }

    public void sendMessage(String receiver, String content) {
        if (receiver == null || content == null || content.isBlank()) {
            return;
        }

        boolean sent = client.sendMessage(receiver, content);

        if (sent) {
            chatView.getMessageArea().append(
                "You -> " +
                (receiver.isBlank() ? "Everyone" : receiver) +
                ": " + content + "\n"
            );
        }
    }

    public void selectUser(User user) {
        selectedUser = user;
    }

    public void disconnect() {
        client.disconnect();
    }

    // ClientListener callbacks
    public void onLoginSuccess() {
        SwingUtilities.invokeLater(() -> {
            loginView.setVisible(false);
            chatView.setVisible(true);
        });
    }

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

    public void onUserJoined(String username) {
        SwingUtilities.invokeLater(() -> {
            chatView.getOfflineUsersModel().removeElement(username);

            if (!chatView.getOnlineUsersModel().contains(username)
                    && !username.equals(currentUsername)) {
                chatView.getOnlineUsersModel().addElement(username);
            }
        });
    }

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

    public void onMessageReceived(String sender, String content) {
        SwingUtilities.invokeLater(() -> {
            chatView.getMessageArea().append(sender + ": " + content + "\n");
        });
    }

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