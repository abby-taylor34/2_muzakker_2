package cs.mimicry.mimicryfrontend.backendInfo;

/**
 * @author Corbyn Huynh
 * This class models a notification object that is received from backend.
 */
public class NotificationModel {
    private String message; // message of the notification
    private String fromUsername; // the username of the sender
    private String toUsername; // the username of the receiver
    private int id; // id of the notification
    private int fromId; // the id of the sender
    private int toId; // the id of the receiver
    private String timestamp; // timestamp of the notification
    private String type; // the type of the notification
    private boolean read; // boolean if the notification has been read or not

    /* Getters and setters */

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public String getFromUsername() {
        return fromUsername;
    }
    public void setFromUsername(String fromUsername) {
        this.fromUsername = fromUsername;
    }
    public String getToUsername() {
        return toUsername;
    }
    public void setToUsername(String toUsername) {
        this.toUsername = toUsername;
    }
    public int getNotifId() { return id; }
    public void setNotifId(int notifId) { this.id = notifId; }
    public int getFromId() { return fromId; };
    public void setFromId(int id) { this.fromId = id; }
    public int getToId() { return toId; }
    public void setToId(int id) { this.toId = id; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public boolean isRead() {
        return read;
    }
    public void setRead(boolean seen) {
        this.read = seen;
    }
}
