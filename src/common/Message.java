package common;
import java.util.List;

public class Message {
    private MessageType type;
    private String sender;
    private String receiver;
    private String content;
    private List<String> onlineUsers;

    public Message() {
        type = null;
        sender = null;
        receiver = null;
        content = null;
        onlineUsers = null;
    }

    public Message(MessageType Type, String Sender, String Receiver, String Content, List<String> OnlineUsers) {
        this.type = Type;
        this.sender = Sender;
        this.receiver = Receiver;
        this.content = Content;
        this.onlineUsers = OnlineUsers;
    }

    public MessageType getMessageType() {
        return this.type;
    }

    public String getSender() {
        return this.sender;
    }

    public String getReceiver() {
        return this.receiver;
    }

    public String getContent() {
        return this.content;
    }

    public List<String> getOnlineUsers() {
        return this.onlineUsers;
    }

    public void setMessageType(MessageType t) {
        this.type = t;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setOnlineUsers(List<String> Online) {
        this.onlineUsers = Online;
    }
}
