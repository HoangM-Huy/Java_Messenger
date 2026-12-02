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
        if (!isNameTaken(username)) {
            onlineUsers.putIfAbsent(username, clientHandler);
            return true;
        }
        return false;
    }

    public boolean removeUser(String username, ClientHandler clientHandler) {
        return onlineUsers.remove(username, clientHandler);
    }

    public ClientHandler getUser(String username) {
        return onlineUsers.get(username);
    }

    public boolean isNameTaken(String username) {
        if (onlineUsers.containsKey(username)) {
            return true;
        }
        return false;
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
        for (ClientHandler clientHandler : onlineUsers.values()) {
            if (!clientHandler.getUsername().equals(username)) {
                clientHandler.sendMessage(userJoinedMessage);
            }
        }
    }

    public void broadcastUserLeft(String username) {
        Message userLeftMessage = new Message(MessageType.USER_LEFT, username, null, null, null);
        for (ClientHandler clientHandler : onlineUsers.values()) {
            clientHandler.sendMessage(userLeftMessage);
        }
    }
}