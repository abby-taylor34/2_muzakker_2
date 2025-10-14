package com.mimicry.Profile;

import com.mimicry.User.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

public class ProfileViewResponseDTO {

    private Long id;
    private String username;
    private String status;
    private LocalDateTime lastActive;
    private LocalDate joinDate;
    private int totalGamesWon;
    private int totalKills;
    private int membershipDuration;
    private boolean isOwner;
    private boolean isFriend;
    private Set<FriendDTO> friends;

    // Full constructor
    public ProfileViewResponseDTO(Long id, String username, String status, LocalDateTime lastActive,
                                  LocalDate joinDate, int membershipDuration,
                                  boolean isOwner, boolean isFriend, Set<FriendDTO> friends) {
        this.id = id;
        this.username = username;
        this.status = status;
        this.lastActive = lastActive;
        this.joinDate = joinDate;
        this.membershipDuration = membershipDuration;
        this.isOwner = isOwner;
        this.isFriend = isFriend;
        this.friends = friends;
    }

    // Constructor from Profile object
    public ProfileViewResponseDTO(Profile profile, boolean isOwner, boolean isFriend) {
        this.id = profile.getId();
        User player = profile.getPlayer();
        this.username = player.getUsername();
        this.status = profile.getStatus();
        this.lastActive = profile.getLastActive();
        this.joinDate = profile.getJoinDate();
        this.membershipDuration = profile.getMembershipDurationInDays();
        this.totalKills = profile.getTotalKills();
        this.totalGamesWon = profile.getTotalGamesWon();
        this.friends = profile.getFriends().stream()
                .map(u -> new FriendDTO(u.getId(), u.getUsername()))
                .collect(Collectors.toSet());
        this.isOwner = isOwner;
        this.isFriend = isFriend;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getLastActive() {
        return lastActive;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public int getMembershipDuration() {
        return membershipDuration;
    }

    public int getTotalKills() {
        return totalKills;
    }

    public int getTotalGamesWon() {
        return totalGamesWon;
    }

    public boolean isOwner() {
        return isOwner;
    }

    public boolean isFriend() {
        return isFriend;
    }

    public Set<FriendDTO> getFriends() {
        return friends;
    }

    // Inner DTO for friends
    public static class FriendDTO {
        private Long id;
        private String username;

        public FriendDTO(Long id, String username) {
            this.id = id;
            this.username = username;
        }

        public Long getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }
    }
}

