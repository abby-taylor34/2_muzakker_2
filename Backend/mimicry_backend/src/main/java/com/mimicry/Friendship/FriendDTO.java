package com.mimicry.Friendship;

public class FriendDTO {

    private Long friendshipId; // the friendship row id
    private Long userId;       // the friend's user id
    private String username;   // the friend's username

    public FriendDTO() {}

    public FriendDTO(Long friendshipId, Long userId, String username) {
        this.friendshipId = friendshipId;
        this.userId = userId;
        this.username = username;
    }

    public Long getFriendshipId() { return friendshipId; }
    public void setFriendshipId(Long friendshipId) { this.friendshipId = friendshipId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
