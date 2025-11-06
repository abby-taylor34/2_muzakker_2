package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages WebSocket connections and distributes events to registered listeners.
 * This class acts as a central hub for all WebSocket communication.
 */
public class WebSocketManager extends WebSocketClient {

    private static WebSocketManager instance;
    private List<WebSocketListener> listeners;

    // Static reference for easy access (matches your GamePanel usage)
    public static WebSocketClient webSocketClient;

    private WebSocketManager(URI serverUri) {
        super(serverUri);
        this.listeners = new ArrayList<>();
    }

    /**
     * Initialize the WebSocket connection
     * @param serverUrl The WebSocket server URL (e.g., "ws://yourserver.com:8080/game")
     * @return The WebSocketManager instance
     */
    public static WebSocketManager initialize(String serverUrl) {
        try {
            URI serverUri = new URI(serverUrl);
            instance = new WebSocketManager(serverUri);
            webSocketClient = instance; // Set static reference
            //System.out.println(serverUri);
            instance.connect();
            return instance;
        } catch (Exception e) {
            System.err.println("Failed to initialize WebSocket: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get the singleton instance
     */
    public static WebSocketManager getInstance() {
        return instance;
    }

    /**
     * Add a listener to receive WebSocket events
     */
    public void addListener(WebSocketListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
            System.out.println("Added WebSocket listener: " + listener.getClass().getSimpleName());
        }
    }

    /**
     * Remove a listener
     */
    public void removeListener(WebSocketListener listener) {
        listeners.remove(listener);
        System.out.println("Removed WebSocket listener: " + listener.getClass().getSimpleName());
    }

    /**
     * Clear all listeners
     */
    public void clearListeners() {
        listeners.clear();
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("WebSocketManager: Connection opened");

        // Notify all listeners
        for (WebSocketListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onWebSocketOpen(handshakedata);
            } catch (Exception e) {
                System.err.println("Error notifying listener onOpen: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onMessage(String message) {
        System.out.println("WebSocketManager: Received message: " + message);

        // Notify all listeners
        for (WebSocketListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onWebSocketMessage(message);
            } catch (Exception e) {
                System.err.println("Error notifying listener onMessage: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        String closeReason = remote ? "Remote" : "Local";
        System.out.println("WebSocketManager: Connection closed by " + closeReason +
                " - Code: " + code + ", Reason: " + reason);

        // Notify all listeners
        for (WebSocketListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onWebSocketClose(code, reason, remote);
            } catch (Exception e) {
                System.err.println("Error notifying listener onClose: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onError(Exception ex) {
        System.err.println("WebSocketManager: Error occurred - " + ex.getMessage());
        ex.printStackTrace();

        // Notify all listeners
        for (WebSocketListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onWebSocketError(ex);
            } catch (Exception e) {
                System.err.println("Error notifying listener onError: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Send a message to the server
     * @param message The message to send
     */
    public void sendMessage(String message) {
        if (isOpen()) {
            send(message);
        } else {
            System.err.println("Cannot send message - WebSocket is not connected");
        }
    }

    /**
     * Check if connection is open
     */
    public boolean isConnected() {
        return isOpen();
    }

    /**
     * Disconnect and clean up
     */
    public void disconnect() {
        if (isOpen()) {
            close();
        }
        clearListeners();
        instance = null;
        webSocketClient = null;
    }
}