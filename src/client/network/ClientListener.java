package client.network;

import java.util.List;

public interface ClientListener {
    void onLoginSuccess();

    void onLoginFailure(String reason);

    void onUserListReceived(List<String> users);

    void onUserJoined(String username);

    void onUserLeft(String username);

    void onMessageReceived(String sender, String content);

    void onMessageError(String error);

    void onDisconnected();
}