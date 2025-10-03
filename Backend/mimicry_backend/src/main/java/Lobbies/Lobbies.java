package Lobbies;


import jakarta.persistence.*;

@Entity
@Table(name = "lobbies")
public class Lobbies {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private int id;

    @Column(name = "player_count")
    private int playerCount;

    @Column(name = "lobby_code",  nullable = false, unique = true)
    private int lobbyCode;

    @Column(name = "is_private")
    private boolean isPrivate;

    @Column(name = "room_owner_id")
    private Long ownerId;

    public Lobbies() {
        this.isPrivate = false;
        this.lobbyCode = 0; //randomize it
        this.playerCount = 0;
    }

    public Lobbies(Long ownerId){
        this.isPrivate = true;
        this.lobbyCode = 0;
        this.playerCount = 1; //since the owner is one player
        this.ownerId = ownerId;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    public int getLobbyCode() {
        return lobbyCode;
    }

    public void setLobbyCode(int lobbyCode) {
        this.lobbyCode = lobbyCode;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
