package com.mimicry.Profile;

import com.mimicry.User.User;
import com.mimicry.User.UserType;
import jakarta.persistence.*;
import java.util.Date;

/**
 * Represents a player's profile, including account details,
 * gameplay statistics, and cosmetic information.
 * Each profile is uniquely associated with a single user.
 *
 * AUTHOR: ANNA HLUSAK
 */
@Entity
@Table(name = "profile")
public class Profile {

    /**
     * Primary key of the profile entry.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The user associated with this profile.
     * Each user may only have one profile.
     */
    @OneToOne
    @JoinColumn(name = "player_id", nullable = false, unique = true)
    private User player;

    /**
     * Current status message or activity indicator.
     */
    private String status;

    /**
     * Abby: I made the date and timestamp as Date objects instead for easier parsing
     * and compatibility with the NotificationWebsocket.
     * lastActive remains a timestamp and joinDate remains a date.
     */
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastActive;// Last online timestamp
    @Temporal(TemporalType.DATE)
    private Date joinDate;        // Account creation date
    private int totalKills = 0;
    private int totalGamesWon = 0;
    private String profilePicture;     // optional cosmetic avatar

    /**
     * Default constructor required by JPA.
     */
    public Profile() {}

    /**
     * Constructs a profile with the given basic attributes.
     *
     * @param player the user associated with this profile
     * @param status player status message
     * @param lastActive timestamp of last activity
     * @param joinDate date the user joined
     */
    public Profile(User player, String status, Date lastActive, Date joinDate) {
        this.player = player;
        this.status = status;
        this.lastActive = lastActive;
        this.joinDate = joinDate;
    }

    /**
     * Getters and Setters for all fields.
     * Used by JPA and frameworks like Spring Boot for data binding.
     */
    public Long getId() { return id; }

    public User getPlayer() { return player; }
    public void setPlayer(User player) { this.player = player; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getLastActive() { return lastActive; }
    public void setLastActive(Date lastActive) { this.lastActive = lastActive; }

    public Date getJoinDate() { return joinDate; }
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; }

    public int getTotalKills() { return totalKills; }
    public void setTotalKills(int totalKills) { this.totalKills = totalKills; }

    public int getTotalGamesWon() { return totalGamesWon; }
    public void setTotalGamesWon(int totalGamesWon) { this.totalGamesWon = totalGamesWon; }

    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }


    // ---------------- Helper Methods ----------------
    public int getMembershipDurationInDays() {
        long diff = (new Date().getTime() - joinDate.getTime());
        return (int) (diff / (1000 * 60 * 60 * 24));
    }

    public boolean isAdmin() {
        return getPlayer().getType() == UserType.ADMIN;
    }
}
