package com.example.demo.exp;


public class FriendsNotification {
    private String username;
    private String friendUsername;
    private String message;

    public FriendsNotification() {}

    public FriendsNotification(String username, String friendUsername, String message) {
        this.username = username;
        this.friendUsername = friendUsername;
        this.message = message;
    }

    // getters & setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFriendUsername() { return friendUsername; }
    public void setFriendUsername(String friendUsername) { this.friendUsername = friendUsername; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
