package client.network;
import common.MessageType;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Client {
    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private volatile boolean connected;
    private Thread listenerThread;
    private boolean disconnecting;
    private ClientListener listener;

    public Client() {

    }

    public void setListener(ClientListener listener) {
        this.listener = listener;
    }

    public boolean connect(String host, int port) {
        
        try {
            socket = new Socket(host, port);
            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());
            connected = true;
        } catch (IOException e) {
            try {
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            connected = false;
            e.printStackTrace();
        }
        return connected;
    }

    public void login(String username) {
        synchronized (this) {
            if (disconnecting || !connected) {
                System.err.println("Cannot login: Client is disconnecting or not connected.");
                return;
            }

            try {
                output.writeUTF(MessageType.LOGIN.name());
                output.writeUTF(username);
                output.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void listen() {
        try {
            while (connected) {
                MessageType type = MessageType.valueOf(input.readUTF());

                switch (type) {
                    case LOGIN_SUCCESS:
                        if (listener != null) {
                            listener.onLoginSuccess();
                        }
                        break;

                    case LOGIN_FAILURE:
                        String reason = input.readUTF();
                        if (listener != null) {
                            listener.onLoginFailure(reason);
                        }
                        break;

                    case USER_LIST:
                        int userCount = input.readInt();
                        List<String> users = new ArrayList<>();

                        for (int i = 0; i < userCount; i++) {
                            users.add(input.readUTF());
                        }

                        if (listener != null) {
                            listener.onUserListReceived(users);
                        }
                        break;

                    case USER_JOINED:
                        String newUser = input.readUTF();
                        if (listener != null) {
                            listener.onUserJoined(newUser);
                        }
                        break;

                    case USER_LEFT:
                        String leftUser = input.readUTF();
                        if (listener != null) {
                            listener.onUserLeft(leftUser);
                        }
                        break;

                    case RECEIVE_MESSAGE:
                        String sender = input.readUTF();
                        String messageContent = input.readUTF();

                        if (listener != null) {
                            listener.onMessageReceived(sender, messageContent);
                        }
                        break;

                    case MESSAGE_ERROR:
                        String errorMessage = input.readUTF();
                        if (listener != null) {
                            listener.onMessageError(errorMessage);
                        }
                        break;

                    default:
                        disconnect();
                        return;
                }
            }
        } catch (IOException e) {
            cleanup();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid message type received: " + e.getMessage());
            cleanup();
        }
    }

    public void startListening() {
        if (connected) {
            listenerThread = new Thread(this::listen);
            listenerThread.start();
        }
    }

    public boolean sendMessage(String receiver, String content) {
        synchronized (this) {
            if (disconnecting || !connected) {
                return false;
            }
            try {
                output.writeUTF(MessageType.SEND_MESSAGE.name());
                output.writeUTF(receiver);
                output.writeUTF(content);
                output.flush();
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }
    }

    public void disconnect() {
        synchronized (this) {
            if (disconnecting) {
                return;
            }

            disconnecting = true;

            if (connected) {
                connected = false;

                try {
                    output.writeUTF(MessageType.DISCONNECT.name());
                    output.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        cleanup();
    }

    private void cleanup() {
        connected = false;
        try {
            if (input != null) {
                input.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            if (output != null) {
                output.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (listener != null) {
            listener.onDisconnected();
        }
    }
}