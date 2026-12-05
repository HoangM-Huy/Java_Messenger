package client.view;
import java.awt.*;
import javax.swing.*;

public class Chat extends JFrame {
    private JList<String> onlineUsersList;
    private JList<String> offlineUsersList;

    private DefaultListModel<String> onlineUsersModel;
    private DefaultListModel<String> offlineUsersModel;

    private JTextArea messageArea;
    private JTextField messageField;

    private JButton sendButton;
    private JButton broadcastButton;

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

        messageArea = new JTextArea();
        messageArea.setEditable(false);

        JScrollPane messageScrollPane = new JScrollPane(messageArea);
        messageScrollPane.setBorder(BorderFactory.createTitledBorder("Messages"));

        messageField = new JTextField();
        sendButton = new JButton("Send");
        broadcastButton = new JButton("Broadcast");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.add(broadcastButton);
        buttonPanel.add(sendButton);

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        setLayout(new BorderLayout(10, 10));

        add(userPanel, BorderLayout.WEST);
        add(messageScrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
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

    public JTextArea getMessageArea() {
        return messageArea;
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
}