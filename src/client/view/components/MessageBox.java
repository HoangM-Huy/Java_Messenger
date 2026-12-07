
package client.view.components;

import client.model.ChatMessage;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MessageBox extends JPanel {

    public MessageBox(ChatMessage message) {
        setLayout(new BorderLayout(5, 5));
        setBorder(new EmptyBorder(8, 12, 8, 12));
        setOpaque(true);

        JLabel senderLabel = new JLabel(message.getSender());
        senderLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JTextArea contentArea = new JTextArea(message.getContent());
        contentArea.setFont(new Font("Arial", Font.PLAIN, 14));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setFocusable(false);
        contentArea.setOpaque(false);

        // Limit the bubble's content width.
        contentArea.setSize(new Dimension(250, Short.MAX_VALUE));

        Dimension contentSize = contentArea.getPreferredSize();
        contentArea.setPreferredSize(
            new Dimension(250, contentSize.height)
        );

        add(senderLabel, BorderLayout.NORTH);
        add(contentArea, BorderLayout.CENTER);

        if (message.isSentByMe()) {
            setBackground(new Color(210, 235, 255));
            senderLabel.setForeground(new Color(30, 90, 150));
        } else {
            setBackground(new Color(235, 235, 235));
            senderLabel.setForeground(new Color(80, 80, 80));
        }

        Dimension preferred = getPreferredSize();
        setMaximumSize(preferred);
    }
}
