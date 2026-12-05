package client;

import client.controller.ChatController;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatController::new);
    }
}