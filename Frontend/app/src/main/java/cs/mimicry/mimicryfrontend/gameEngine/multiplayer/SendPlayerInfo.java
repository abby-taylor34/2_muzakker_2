package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.content.Context;
import android.graphics.PointF;

import org.java_websocket.handshake.ServerHandshake;

import cs.mimicry.mimicryfrontend.gameEngine.GamePanel;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;

public class SendPlayerInfo implements WebSocketListener{

    private float x;
    private float y;


    public SendPlayerInfo(){
    }

    public PointF receivedCoord(float x, float y){
        PointF pos = new PointF(x, y);
        String posToString = pos.toString();
        //WebSocketManager.getInstance().sendMessage(posToString); //Def needs an update but I'll get to it in the morning
        return pos;
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {

    }

    @Override
    public void onWebSocketMessage(String message) {

    }

    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {

    }

    @Override
    public void onWebSocketError(Exception ex) {

    }
}
