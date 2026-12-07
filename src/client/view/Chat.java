package client.view;
import client.model.ChatMessage;
import client.view.components.MessageBox;
import java.awt.*;
import javax.swing.*;

public class Chat extends JFrame {
    private JList<String> onlineUsersList;
    private JList<String> offlineUsersList;

    private DefaultListModel<String> onlineUsersModel;
    private DefaultListModel<String> offlineUsersModel;

    private JPanel messagePanel;
    private JScrollPane messageScrollPane;
    private JTextField messageField;

    private JButton sendButton;
    private JButton broadcastButton;

    private JLabel usernameLabel;

    public Chat() {
        setTitle("Your Chat");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        onlineUsersModel = new DefaultListModel<>();
        onlineUsersList = new JList<>(onlineUsersModel);

        JScrollPane onlineScrollPane = new JScrollPane(onlineUsersList);
        onlineScrollPane.setBorder(BorderFactory.createTitledBorder("Online Users"));

        offlineUsersModel = new DefaultListModel<>();
        offlineUsersList = new JList<>(offlineUsersModel);
        JScrollPane offlineScrollPane = new JScrollPane(offlineUsersList);
        offlineScrollPane.setBorder(BorderFactory.createTitledBorder("Offline Users"));

        JSplitPane userSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, onlineScrollPane, offlineScrollPane);

        userSplitPane.setResizeWeight(0.5);
        userSplitPane.setDividerLocation(0.5);

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setPreferredSize(new Dimension(220, 0));
        userPanel.add(userSplitPane, BorderLayout.CENTER);

        messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBackground(Color.WHITE);

        messageScrollPane = new JScrollPane(messagePanel);
        messageScrollPane.setBorder(BorderFactory.createTitledBorder("Messages"));
        messageScrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        messageScrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        messageField = new JTextField();
        sendButton = new JButton("Send");
        broadcastButton = new JButton("Broadcast");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.add(sendButton);
        buttonPanel.add(broadcastButton);


        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JLabel messageLabel = new JLabel("Message:");
        usernameLabel = new JLabel("Logged in as: ");
        inputPanel.add(usernameLabel, BorderLayout.NORTH);
        inputPanel.add(messageLabel, BorderLayout.WEST);
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        setLayout(new BorderLayout(10, 10));

        add(userPanel, BorderLayout.WEST);
        add(messageScrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
    }

    public void addMessage(ChatMessage message) {
        MessageBox messageBox = new MessageBox(message);

        JPanel messageRow = new JPanel(new BorderLayout());
        messageRow.setOpaque(false);

        messageRow.setBorder(
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        if (message.isSentByMe()) {
            messageRow.add(messageBox, BorderLayout.EAST);
        } else {
            messageRow.add(messageBox, BorderLayout.WEST);
        }

        messageRow.setMaximumSize(
            new Dimension(Integer.MAX_VALUE,
                        messageRow.getPreferredSize().height)
        );

        messagePanel.add(messageRow);

        messagePanel.revalidate();
        messagePanel.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar verticalBar = messageScrollPane.getVerticalScrollBar();
            verticalBar.setValue(verticalBar.getMaximum());
        });
    }

    public JList<String> getOnlineUsersList() {
        return onlineUsersList;
    }

    public JList<String> getOfflineUsersList() {
        return offlineUsersList;
    }

    public DefaultListModel<String> getOnlineUsersModel() {
        return onlineUsersModel;
    }

    public DefaultListModel<String> getOfflineUsersModel() {
        return offlineUsersModel;
    }

    public JTextField getMessageField() {
        return messageField;
    }

    public JButton getSendButton() {
        return sendButton;
    }

    public JButton getBroadcastButton() {
        return broadcastButton;
    }

    public void setUsername(String username) {
        usernameLabel.setText("Logged in as: " + username);
    }
}