package com.mimicry.Profile;

import com.mimicry.User.User;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Author: Anna Hlusak
 *
 * Returns a DTO for frontend belonging to the user logged in
 **/
public class ProfileViewResponseDTO {

    private Long id;
    private String username;
    private String status;
    private LocalDateTime lastActive;
    private LocalDate joinDate;
    private int totalGamesWon;
    private int totalKills;
    private int membershipDuration;
    private String profilePicture;

    private boolean isOwner;
    private boolean isFriend;

    public ProfileViewResponseDTO(Profile profile, boolean isOwner, boolean isFriend) {
        this.id = profile.getId();
        User player = profile.getPlayer();
        this.username = player.getUsername();
        this.status = profile.getStatus();
        this.lastActive = profile.getLastActive();
        this.joinDate = profile.getJoinDate();
        this.totalKills = profile.getTotalKills();
        this.totalGamesWon = profile.getTotalGamesWon();
        this.membershipDuration = profile.getMembershipDurationInDays();
        this.profilePicture = profile.getProfilePicture();
        this.isOwner = isOwner;
        this.isFriend = isFriend;
    }

    /** ---------------- Getters ---------------- **/
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getStatus() { return status; }
    public LocalDateTime getLastActive() { return lastActive; }
    public LocalDate getJoinDate() { return joinDate; }
    public int getTotalKills() { return totalKills; }
    public int getTotalGamesWon() { return totalGamesWon; }
    public int getMembershipDuration() { return membershipDuration; }
    public String getProfilePicture() { return profilePicture; }
    public boolean isOwner() { return isOwner; }
    public boolean isFriend() { return isFriend; }
}
