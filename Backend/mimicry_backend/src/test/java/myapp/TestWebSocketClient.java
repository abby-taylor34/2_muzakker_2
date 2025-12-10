package myapp;

import jakarta.websocket.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: Abby Taylor
 * @Date: 12/08/2025
 *
 * TestWebSocketClient makes a test connection to a WebSocket object so we can
 * test it via LocalHost without any detrimental issues within the true WebSocket client.
 */
@ClientEndpoint
public class TestWebSocketClient {
    /*
    Initialize all objects needed.
     */
    private CountDownLatch latch = new CountDownLatch(1);
    private List<String> messages = new ArrayList<>();
    private Session session;

    /*
    Mock onOpen function that intializes the function and sends a connection message.
     */
    @OnOpen
    public void onOpen(Session session) {
        System.out.println("Connected to WebSocket");
        this.session = session;
        latch.countDown();
    }

    /*
    Mock onMessage function that adds the message to the messages list and logs it.
     */
    @OnMessage
    public void onMessage(String message) {
        System.out.println("Received: " + message);
        messages.add(message);
    }

    /*
    Mock onClose method that closes the session connection and logs the reason
    if there is a specific one.
     */
    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        System.out.println("Connection closed: " + closeReason);
    }

    /*
    Mock onError method that throws the error if needed.
     */
    @OnError
    public void onError(Throwable error) {
        System.err.println("WebSocket error: " + error.getMessage());
    }

    /*
    Mock sendMessage function that will make sure the session is not
    null or is not closed and send the message via the BasicRemote()
     */
    public void sendMessage(String message) throws Exception {
        if (session != null && session.isOpen()) {
            session.getBasicRemote().sendText(message);
        }
    }

    /*
    Await connections with whatever time is needed for the system to catch
    up so we don't have any lazy intializing errors or misconnections.
     */
    public boolean awaitConnection(long timeout, TimeUnit unit) throws InterruptedException {
        return latch.await(timeout, unit);
    }

    /*
    Return the array list of message recieved for a connection client.
     */
    public List<String> getMessages() {
        return new ArrayList<>(messages);
    }

    /*
    Close the session.
     */
    public void close() throws Exception {
        if (session != null) {
            session.close();
        }
    }
}

