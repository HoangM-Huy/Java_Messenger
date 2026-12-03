package server;
import common.Message;
import common.MessageType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserManager {
    private final Map<String, ClientHandler> onlineUsers;

    public UserManager() {
        this.onlineUsers = new ConcurrentHashMap<>();
    }

    public boolean registerUser(String username, ClientHandler clientHandler) {
        return onlineUsers.putIfAbsent(username, clientHandler) == null;
    }

    public boolean removeUser(String username, ClientHandler clientHandler) {
        return onlineUsers.remove(username, clientHandler);
    }

    public ClientHandler getUser(String username) {
        return onlineUsers.get(username);
    }

    public boolean isNameTaken(String username) {
        return onlineUsers.containsKey(username);
    }

    public int getOnlineUserCount() {
        return onlineUsers.size();
    }

    public List<String> getOnlineUsers() {
        return new ArrayList<>(onlineUsers.keySet());
    }

    public void broadcastUserList(ClientHandler newUser) {
        List<String> onlineUsersList = getOnlineUsers();
        Message userListMessage = new Message(MessageType.USER_LIST, null, null, null, onlineUsersList);
        newUser.sendMessage(userListMessage);
    }

    public void broadcastUserJoined(String username) {
        Message userJoinedMessage = new Message(MessageType.USER_JOINED, username, null, null, null);
        for (Map.Entry<String, ClientHandler> entry : onlineUsers.entrySet()) {
            if (!entry.getKey().equals(username)) {
                entry.getValue().sendMessage(userJoinedMessage);
            }
        }
    }

    public void broadcastUserLeft(String username) {
        Message userLeftMessage = new Message(MessageType.USER_LEFT, username, null, null, null);
        for (Map.Entry<String, ClientHandler> entry : onlineUsers.entrySet()) {
            entry.getValue().sendMessage(userLeftMessage);
        }
    }

    public boolean sendDirectMessage(String sender, String receiver, String content) {
        ClientHandler receiverHandler = onlineUsers.get(receiver);
        if (receiverHandler != null) {
            Message directMessage = new Message(MessageType.RECEIVE_MESSAGE, sender, receiver, content, null);
            receiverHandler.sendMessage(directMessage);
            return true;
        }
        return false;
    }

    public void broadcastMessage(String sender, String content) {
        Message broadcastMessage = new Message(MessageType.RECEIVE_MESSAGE, sender, null, content, null);
        for (Map.Entry<String, ClientHandler> entry : onlineUsers.entrySet()) {
            if (!entry.getKey().equals(sender)) {
                entry.getValue().sendMessage(broadcastMessage);
            }
        }
    }
}