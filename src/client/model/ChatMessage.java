package client.model;

public class ChatMessage {
    private String sender;
    private String content;
    private boolean sentByMe;

    public ChatMessage(String sender, String content, boolean sentByMe) {
        this.sender = sender;
        this.content = content;
        this.sentByMe = sentByMe;
    }

    public String getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public boolean isSentByMe() {
        return sentByMe;
    }
}