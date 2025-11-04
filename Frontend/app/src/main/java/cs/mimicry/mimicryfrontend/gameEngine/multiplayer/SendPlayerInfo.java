package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.content.Context;
import android.graphics.PointF;

import org.java_websocket.handshake.ServerHandshake;

import cs.mimicry.mimicryfrontend.gameEngine.GamePanel;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;

public class SendPlayerInfo implements WebSocketListener{

    private float x;
    private float y;

    private Coordinates coordinates;


    public SendPlayerInfo(){
        this.coordinates = new Coordinates();
    }

    public PointF receivedCoord(float cameraX, float cameraY){
        x = coordinates.getCoordX(cameraX);
        y = coordinates.getCoordY(cameraY);
        System.out.println(x + ", " + y); //Currently printing the player postion but they are NEGATIVE
                                                        // which is a big note, we'll have to switch them to positive when we want to send them very websockets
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
