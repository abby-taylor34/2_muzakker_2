package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Notifications;

import android.util.Log;

import com.google.gson.Gson;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Corbyn Huynh
 * // Slightly modified by Corbyn Huynh //
 * Singleton websocket manager specifically for notifications. This manager adds any incoming
 * notification to its receivedNotifications list, while the Notifications websocket is open
 * in either ProfileActivity or NotificationsActivity.
 */
public class NotificationsWebSocketManager {

    private static NotificationsWebSocketManager instance;
    private MyWebSocketClient webSocketClient;
    private NotificationsWebSocketListener webSocketListener;
    private Gson gson = new Gson();

    // Because Notifications websocket is instantiated in ProfileActivity, the websocket receives
    // all notifications in ProfileActivity, thus not properly sending the notifications correctly
    // to NotificationsActivity. To mitigate this, we save all received notifications to an arrayList
    // inside the websocket manager, so NotificationsActivity can display and receive the notifications
    // technically received by ProfileActivity.
    public List<NotificationModel> receivedNotifications = new ArrayList<>();
    private NotificationsWebSocketManager() {}

    /**
     * Retrieves a synchronized instance of the WebSocketManager, ensuring that
     * only one instance of the WebSocketManager exists throughout the application.
     * Synchronization ensures thread safety when accessing or creating the instance.
     *
     * @return A synchronized instance of WebSocketManager.
     */
    public static synchronized NotificationsWebSocketManager getInstance() {
        if (instance == null) {
            instance = new NotificationsWebSocketManager();
        }
        return instance;
    }

    /**
     * Sets the WebSocketListener for this WebSocketManager instance. The WebSocketListener
     * is responsible for handling WebSocket events, such as received messages and errors.
     *
     * @param listener The WebSocketListener to be set for this WebSocketManager.
     */
    public void setWebSocketListener(NotificationsWebSocketListener listener) {
        this.webSocketListener = listener;
    }

    /**
     * Removes the currently set WebSocketListener from this WebSocketManager instance.
     * This action effectively disconnects the listener from handling WebSocket events.
     */
    public void removeWebSocketListener() {
        this.webSocketListener = null;
    }

    /**
     * returns the list of received notifications when the websocket was opened
     * @return receivedNotifications list
     */
    public synchronized List<NotificationModel> getReceivedNotifications() {
        return new ArrayList<>(receivedNotifications);
    }

    /**
     * Initiates a WebSocket connection to the specified server URL. This method
     * establishes a connection with the WebSocket server located at the given URL.
     *
     * @param serverUrl The URL of the WebSocket server to connect to.
     */
    public void connectWebSocket(String serverUrl) {
        try {
            URI serverUri = URI.create(serverUrl);
            if (webSocketClient != null && webSocketClient.isOpen()) {
                return;
            }
            webSocketClient = new MyWebSocketClient(serverUri);
            webSocketClient.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends a WebSocket message to the connected WebSocket server. This method allows
     * the application to send a message to the server through the established WebSocket
     * connection.
     *
     * @param message The message to be sent to the WebSocket server.
     */
    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
        }
    }

    /**
     * Disconnects the WebSocket connection, terminating the communication with the
     * WebSocket server.
     */
    public void disconnectWebSocket() {
        if (webSocketClient != null) {
            try {
                webSocketClient.close();
            } catch (Exception ignored) {}
            webSocketClient = null;
        }
        webSocketListener = null;
    }

    public void resetNotificationsWebSocketManager() {
        disconnectWebSocket();
        receivedNotifications.clear();
        instance = null;
    }



    /**
     * A private inner class that extends WebSocketClient and represents a WebSocket
     * client instance tailored for specific functionalities within the WebSocketManager.
     * This class encapsulates the WebSocketClient and provides custom behavior or
     * handling for WebSocket communication as needed by the application.
     */
    private class MyWebSocketClient extends WebSocketClient {

        private MyWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        /**
         * Called when the WebSocket connection is successfully opened and a handshake
         * with the server has been completed. This method is invoked to handle the event
         * when the WebSocket connection becomes ready for sending and receiving messages.
         *
         * @param handshakedata The ServerHandshake object containing details about the
         *                      handshake with the server.
         */
        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d("WebSocket", "Connected");
            if (webSocketListener != null) {
                webSocketListener.onWebSocketOpen(handshakedata);
            }
        }

        /**
         * Called when a WebSocket message is received from the server. This method is
         * invoked to handle incoming WebSocket messages and allows the application to
         * process and respond to messages as needed.
         *
         * @param message The WebSocket message received from the server as a string.
         */
        @Override
        public void onMessage(String message) {
            Log.d("WebSocket", "Received message: " + message);


            synchronized (NotificationsWebSocketManager.this) {
                NotificationModel notification = gson.fromJson(message, NotificationModel.class);
                receivedNotifications.add(notification);
            }
            if (webSocketListener != null) {
                Log.d("WS_Manager", "Forwarding message to listener.");
                webSocketListener.onWebSocketMessage(message);
            }
        }

        /**
         * Called when the WebSocket connection is closed, either due to a client request
         * or a server-initiated close. This method is invoked to handle the WebSocket
         * connection closure event and provides details about the closure, such as the
         * closing code, reason, and whether it was initiated remotely.
         *
         * @param code   The WebSocket closing code indicating the reason for closure.
         * @param reason A human-readable explanation for the WebSocket connection closure.
         * @param remote A boolean flag indicating whether the closure was initiated remotely.
         *               'true' if initiated remotely, 'false' if initiated by the client.
         */
        @Override
        public void onClose(int code, String reason, boolean remote) {
            Log.d("WebSocket", "Closed");
            if (webSocketListener != null) {
                webSocketListener.onWebSocketClose(code, reason, remote);
            }
        }

        /**
         * Called when an error occurs during WebSocket communication. This method is
         * invoked to handle WebSocket-related errors and allows the application to
         * respond to and log error details.
         *
         * @param ex The Exception representing the WebSocket communication error.
         */
        @Override
        public void onError(Exception ex) {
            Log.d("WebSocket", "Error");
            if (webSocketListener != null) {
                webSocketListener.onWebSocketError(ex);
            }
        }
    }
}

