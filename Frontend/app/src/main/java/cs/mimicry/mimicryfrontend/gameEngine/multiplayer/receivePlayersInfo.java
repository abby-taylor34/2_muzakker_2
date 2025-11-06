package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import org.java_websocket.handshake.ServerHandshake;

import cs.mimicry.mimicryfrontend.gameEngine.entities.otherPlayerCharacter;

public class receivePlayersInfo implements WebSocketListener{
    /*
    Store the player position and direction facing as an object
     */

    public static class recievePlayersInfo {}


    private otherPlayerCharacter player2;

    private otherPlayerCharacter player3;

    private otherPlayerCharacter player4;

    private String getPlayer2Info = "";

    private String getPlayer3Info="";

    private String getPlayer4Info="";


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
