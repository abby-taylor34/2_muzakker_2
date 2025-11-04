package com.mimicry.Profile;

import com.mimicry.User.User;
import com.mimicry.UserStats.UserStats;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Author: Anna Hlusak
 *
 * Entity representing a player's profile within the system.
 *
 * A Profile stores information such as:
 *     Link to the associated User
 *     Current online/offline status
 *     Last active timestamp
 *     Account creation date
 *     Total kills and total games won
 *     Optional profile picture
 *
 * Profiles are updated based on activity tracked in {@link UserStats}.
 */
@Entity
@Table(name = "profile")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "player_id", nullable = false, unique = true)
    private User player;

    @Column(name = "user_id")
    private Long userId;

    @Transient
    private String status;             // ONLINE / OFFLINE

    private LocalDateTime lastActive;  // Last online timestamp
    private LocalDate joinDate;        // Account creation date
    private int totalKills = 0;
    private int totalGamesWon = 0;
    private String profilePicture;     // optional cosmetic avatar

    public Profile() {}

    public Profile(User player, String status, LocalDateTime lastActive, LocalDate joinDate) {
        this.player = player;
        this.status = status;
        this.lastActive = lastActive;
        this.joinDate = joinDate;
    }

    /**
     * Updates statistics according to the UserStats tracker
      * @param userStats
     */
    public void updateFromUserStats(UserStats userStats) {
        this.totalGamesWon = userStats.getTotalGamesWon();
        this.totalKills = userStats.getTotalKills();
        this.lastActive = LocalDateTime.now();
    }

    // ---------------- Getters & Setters ----------------
    public Long getId() { return id; }

    public User getPlayer() { return player; }
    public void setPlayer(User player) { this.player = player; }

    public String getStatus() {
        if (lastActive == null) return "OFFLINE";
        return lastActive.isAfter(LocalDateTime.now().minusMinutes(5)) ? "ONLINE" : "OFFLINE";
    }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getLastActive() { return lastActive; }
    public void setLastActive(LocalDateTime lastActive) { this.lastActive = lastActive; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    public int getTotalKills() { return totalKills; }
    public void setTotalKills(int totalKills) { this.totalKills = totalKills; }

    public int getTotalGamesWon() { return totalGamesWon; }
    public void setTotalGamesWon(int totalGamesWon) { this.totalGamesWon = totalGamesWon; }

    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    public int getMembershipDurationInDays() {
        if (joinDate == null) return 0;
        return (int) ChronoUnit.DAYS.between(joinDate, LocalDate.now());
    }
}
