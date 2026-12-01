package server;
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

    public void removeUser(String username, ClientHandler clientHandler) {
        onlineUsers.remove(username, clientHandler);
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
}