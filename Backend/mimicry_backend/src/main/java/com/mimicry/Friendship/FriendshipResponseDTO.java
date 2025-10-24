package com.mimicry.Friendship;

import java.time.LocalDateTime;

public class FriendshipResponseDTO {
    private Long friendshipId;
    private Long userId;          // the "other" user's id
    private String username;      // the other user's username
    private String status;        // PENDING / ACCEPTED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FriendshipResponseDTO() {}

    public FriendshipResponseDTO(Long friendshipId, Long userId, String username, String status,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.friendshipId = friendshipId;
        this.userId = userId;
        this.username = username;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getFriendshipId() { return friendshipId; }
    public void setFriendshipId(Long friendshipId) { this.friendshipId = friendshipId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
