package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.java_websocket.handshake.ServerHandshake;

import java.util.Iterator;

/**
 * ChatActivity handles the chat interface where users can send and receive messages
 * using a WebSocket connection.
 */
public class ChatActivity extends AppCompatActivity implements WebSocketListener{

    private Button sendBtn;
    private EditText msgEtx;
    private TextView msgTv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        /* initialize UI elements */
        sendBtn = (Button) findViewById(R.id.sendBtn);
        msgEtx = (EditText) findViewById(R.id.msgEdt);
        msgTv = (TextView) findViewById(R.id.tx1);

        /* connect this activity to the websocket instance */
        //So is the websocket one large instance of a server connection that we send things over?
        WebSocketManager.getInstance().setWebSocketListener(ChatActivity.this);

        /* send button listener */
        sendBtn.setOnClickListener(v -> {
            try {
                // send message
                WebSocketManager.getInstance().sendMessage(msgEtx.getText().toString());
                //clear text box once the msg is sent
                msgEtx.setText("");
            } catch (Exception e) {
                Log.d("ExceptionSendMessage:", e.getMessage().toString());
            }
        });

    }
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_W:
                // Move something up
                WebSocketManager.getInstance().sendMessage("w");
                //Toast.makeText(this, "W Pressed", Toast.LENGTH_SHORT).show();
                return true;
            case KeyEvent.KEYCODE_A:
                // Move something left
                WebSocketManager.getInstance().sendMessage("a");
                //Toast.makeText(this, "A Pressed", Toast.LENGTH_SHORT).show();
                return true;
            case KeyEvent.KEYCODE_S:
                // Move something down
                WebSocketManager.getInstance().sendMessage("s");
                //Toast.makeText(this, "S Pressed", Toast.LENGTH_SHORT).show();
                return true;

            case KeyEvent.KEYCODE_D:
                // Move something right
                WebSocketManager.getInstance().sendMessage("d");
                //Toast.makeText(this, "D Pressed", Toast.LENGTH_SHORT).show();
        }
        return super.onKeyDown(keyCode, event);
    }


    /**
     * Called when a message is received from the WebSocket.
     * This method ensures that UI updates happen on the main thread.
     */
    @Override
    public void onWebSocketMessage(String message) {
        /**
         * In Android, all UI-related operations must be performed on the main UI thread
         * to ensure smooth and responsive user interfaces. The 'runOnUiThread' method
         * is used to post a runnable to the UI thread's message queue, allowing UI updates
         * to occur safely from a background or non-UI thread.
         */
        //This might conflict with our gameEngine running on it's own thread, we'll have to see
        //Possible problem solving: Containing all of player information in a separate object that is put at
        //the end of the game into the database
        runOnUiThread(() -> {
            String s = msgTv.getText().toString();
            msgTv.setText(s + "\n"+message);
        });

    }

    @Override
    public void onWebSocketMovement(String movement) {

    }

    /**
     * Called when the WebSocket connection is closed.
     * Displays the closure reason in the TextView.
     *
     * @param code   The status code of the closure
     * @param reason The reason provided for closure
     */
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        String closedBy = remote ? "server" : "local";
        runOnUiThread(() -> {
            String s = msgTv.getText().toString();
            msgTv.setText(s + "---\nconnection closed by " + closedBy + "\nreason: " + reason);
        });
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {}


    @Override
    public void onWebSocketError(Exception ex) {}
}