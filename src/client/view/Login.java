package client.view;
import java.awt.*;
import javax.swing.*;

/**
 * Login
 */
public class Login extends JFrame {
    private JTextField usernameField;
    private JButton loginButton;

    public Login() {
        setTitle("Chat Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Welcome to Chat Application", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel inputPanel = new JPanel(new FlowLayout());
        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField(20);

        inputPanel.add(usernameLabel);
        inputPanel.add(usernameField);

        loginButton = new JButton("Login");

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(loginButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    public JTextField getUsernameField() {
        return usernameField;
    }

    public JButton getLoginButton() {
        return loginButton;
    }
}