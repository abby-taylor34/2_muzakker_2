package cs.mimicry.mimicryfrontend.backendInfo;

public class Lobby {
    private int id;
    private int lobbyCode;
    private int ownerId;
    private boolean isPrivate;
    private String websocketURL;
    private int[] lobbyPlayerIDs;

    public Lobby(int id, int lobbyCode, int ownerId, boolean isPrivate){
        this.id = id;
        this.lobbyCode = lobbyCode;
        this.ownerId = ownerId;
        this.isPrivate = isPrivate;
    }

    public void setId(int id) {
        this.id = id;
    }
    public int getId() {
        return id;
    }
    public void setLobbyCode(int lobbyCode) {
        this.lobbyCode = lobbyCode;
    }
    public int getLobbyCode() {
        return lobbyCode;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }
    public int getOwnerId(){
        return ownerId;
    }

    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public boolean getIsPrivate() {
        return isPrivate;
    }


    public String getWebsocketURL(String websocketURL){ return websocketURL; }

    public void setWebsocketURL(String websocketURL){ this.websocketURL = websocketURL; }

    public int getSpecificPlayerID(int[] lobbyPlayerIDs, int lobbyPlayerID){
        return lobbyPlayerIDs[lobbyPlayerID];
    }
    public void setSpecificPlayerID(int[] lobbyPlayerIDs, int lobbyPlayerID){
        this.lobbyPlayerIDs[lobbyPlayerID] = lobbyPlayerIDs[lobbyPlayerID];
    }
}
