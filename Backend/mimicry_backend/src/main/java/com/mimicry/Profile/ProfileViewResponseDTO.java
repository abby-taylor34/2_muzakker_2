package com.mimicry.Profile;

import com.mimicry.User.User;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Author: Anna Hlusak
 *
 * Returns a DTO for frontend belonging to the user logged in
 **/
public class ProfileViewResponseDTO {

    private Long id;
    private String username;
    private String status;
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastActive;
    @Temporal(TemporalType.DATE)
    private Date joinDate;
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
    public Date getLastActive() { return lastActive; }
    public Date getJoinDate() { return joinDate; }
    public int getTotalKills() { return totalKills; }
    public int getTotalGamesWon() { return totalGamesWon; }
    public int getMembershipDuration() { return membershipDuration; }
    public String getProfilePicture() { return profilePicture; }
    public boolean isOwner() { return isOwner; }
    public boolean isFriend() { return isFriend; }
}
