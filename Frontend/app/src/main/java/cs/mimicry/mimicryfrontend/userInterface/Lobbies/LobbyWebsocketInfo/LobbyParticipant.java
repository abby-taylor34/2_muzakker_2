package cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Represents a participant (player) in a lobby
 * This is different from LobbyInfo which represents the lobby itself
 */
public class LobbyParticipant implements Parcelable {
    private Long participantId;
    private Long userId;
    private String username;
    private Long lobbyId;
    private String lobbyName;
    private boolean isReady;
    private String characterDecal;
    private boolean isOwner;

    public LobbyParticipant() {
    }

    public LobbyParticipant(Long participantId,
                            Long userId,
                            String username,
                            Long lobbyId,
                            String lobbyName,
                            boolean isReady,
                            String characterDecal,
                            boolean isOwner) {
        this.participantId = participantId;
        this.userId = userId;
        this.username = username;
        this.lobbyId = lobbyId;
        this.lobbyName = lobbyName;
        this.isReady = isReady;
        this.characterDecal = characterDecal;
        this.isOwner = isOwner;
    }

    // Parcelable implementation
    protected LobbyParticipant(Parcel in) {
        if (in.readByte() == 0) {
            participantId = null;
        } else {
            participantId = in.readLong();
        }
        if (in.readByte() == 0) {
            userId = null;
        } else {
            userId = in.readLong();
        }
        username = in.readString();
        if (in.readByte() == 0) {
            lobbyId = null;
        } else {
            lobbyId = in.readLong();
        }
        lobbyName = in.readString();
        isReady = in.readByte() != 0;
        characterDecal = in.readString();
        isOwner = in.readByte() != 0;
    }

    public static final Creator<LobbyParticipant> CREATOR = new Creator<LobbyParticipant>() {
        @Override
        public LobbyParticipant createFromParcel(Parcel in) {
            return new LobbyParticipant(in);
        }

        @Override
        public LobbyParticipant[] newArray(int size) {
            return new LobbyParticipant[size];
        }
    };

    // Getters and setters
    public Long getParticipantId() {
        return participantId;
    }

    public void setParticipantId(Long participantId) {
        this.participantId = participantId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getLobbyId() {
        return lobbyId;
    }

    public void setLobbyId(Long lobbyId) {
        this.lobbyId = lobbyId;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean ready) {
        isReady = ready;
    }

    public String getCharacterDecal() {
        return characterDecal;
    }

    public void setCharacterDecal(String characterDecal) {
        this.characterDecal = characterDecal;
    }

    public boolean isOwner() {
        return isOwner;
    }

    public void setOwner(boolean owner) {
        isOwner = owner;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (participantId == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(participantId);
        }
        if (userId == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(userId);
        }
        dest.writeString(username);
        if (lobbyId == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(lobbyId);
        }
        dest.writeString(lobbyName);
        dest.writeByte((byte) (isReady ? 1 : 0));
        dest.writeString(characterDecal);
        dest.writeByte((byte) (isOwner ? 1 : 0));
    }

    @Override
    public String toString() {
        return "LobbyParticipant{" +
                "participantId=" + participantId +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", lobbyId=" + lobbyId +
                ", isReady=" + isReady +
                ", characterDecal='" + characterDecal + '\'' +
                ", isOwner=" + isOwner +
                '}';
    }
}