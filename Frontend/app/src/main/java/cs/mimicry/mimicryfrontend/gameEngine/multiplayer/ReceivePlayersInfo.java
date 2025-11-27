package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import org.java_websocket.handshake.ServerHandshake;

import cs.mimicry.mimicryfrontend.gameEngine.entities.otherPlayerCharacter;

public class ReceivePlayersInfo implements MultiplayerWebSocketListener {
    /*
    Store the player position and direction facing as an object
     */
    //String serverUrl = websocketURL + lobbyCode + user.getUsername(); //API goes websocket, we need to send the URL over a parcelable

    public static class recievePlayersInfo {}


    /*
    We're going to get the usersID from the user, and set them to be player.
    Past this, we can delegate the other players to be otherPlayerCharacter.
    This does mean I will likely need another helper class that gets and sets the user to be displayed
    on their screen as the user.
     */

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
