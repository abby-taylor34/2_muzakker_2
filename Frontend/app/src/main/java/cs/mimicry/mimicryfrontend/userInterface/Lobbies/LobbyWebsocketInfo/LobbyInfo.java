package cs.mimicry.mimicryfrontend.userInterface.Lobbies.LobbyWebsocketInfo;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Represents the lobby metadata (not individual participants)
 */
public class LobbyInfo implements Parcelable {
    private Long id;
    private Integer lobbyCode;
    private String name;
    private Long ownerId;
    private String status;
    private int maxPlayers;
    private int currentPlayers;
    private boolean isPrivate;

    public LobbyInfo() {
    }

    public LobbyInfo(Long id, Integer lobbyCode, String name, Long ownerId) {
        this.id = id;
        this.lobbyCode = lobbyCode;
        this.name = name;
        this.ownerId = ownerId;
    }

    // Parcelable implementation for passing between activities
    protected LobbyInfo(Parcel in) {
        if (in.readByte() == 0) {
            id = null;
        } else {
            id = in.readLong();
        }
        if (in.readByte() == 0) {
            lobbyCode = null;
        } else {
            lobbyCode = in.readInt();
        }
        name = in.readString();
        if (in.readByte() == 0) {
            ownerId = null;
        } else {
            ownerId = in.readLong();
        }
        status = in.readString();
        maxPlayers = in.readInt();
        currentPlayers = in.readInt();
        isPrivate = in.readByte() != 0;
    }

    public static final Creator<LobbyInfo> CREATOR = new Creator<LobbyInfo>() {
        @Override
        public LobbyInfo createFromParcel(Parcel in) {
            return new LobbyInfo(in);
        }

        @Override
        public LobbyInfo[] newArray(int size) {
            return new LobbyInfo[size];
        }
    };

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getLobbyCode() {
        return lobbyCode;
    }

    public void setLobbyCode(Integer lobbyCode) {
        this.lobbyCode = lobbyCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getCurrentPlayers() {
        return currentPlayers;
    }

    public void setCurrentPlayers(int currentPlayers) {
        this.currentPlayers = currentPlayers;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean aPrivate) {
        isPrivate = aPrivate;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (id == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(id);
        }
        if (lobbyCode == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(lobbyCode);
        }
        dest.writeString(name);
        if (ownerId == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(ownerId);
        }
        dest.writeString(status);
        dest.writeInt(maxPlayers);
        dest.writeInt(currentPlayers);
        dest.writeByte((byte) (isPrivate ? 1 : 0));
    }
}