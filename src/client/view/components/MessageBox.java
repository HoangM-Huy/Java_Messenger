package client.view.components;

import client.model.ChatMessage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MessageBox extends JPanel {

    private ChatMessage message;
   
    public MessageBox(ChatMessage message) {
        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel bubble = new JPanel(new BorderLayout(5, 5));
        bubble.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel senderLabel = new JLabel(message.getSender());
        senderLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JTextArea contentArea = new JTextArea(message.getContent());
        contentArea.setFont(new Font("Arial", Font.PLAIN, 14));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setFocusable(false);
        contentArea.setOpaque(false);
        contentArea.setColumns(25);

        // Calculate the required height after allowing text wrapping.
        contentArea.setSize(new Dimension(250, Short.MAX_VALUE));
        Dimension contentSize = contentArea.getPreferredSize();
        contentArea.setPreferredSize(contentSize);

        bubble.add(senderLabel, BorderLayout.NORTH);
        bubble.add(contentArea, BorderLayout.CENTER);

        if (message.isSentByMe()) {
            bubble.setBackground(new Color(210, 235, 255));
            senderLabel.setForeground(new Color(30, 90, 150));
            add(bubble, BorderLayout.EAST);
        } else {
            bubble.setBackground(new Color(235, 235, 235));
            senderLabel.setForeground(new Color(80, 80, 80));
            add(bubble, BorderLayout.WEST);
        }

        bubble.setOpaque(true);

        // Prevent the message component from stretching vertically.
        Dimension preferred = getPreferredSize();
        setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
    }

}
