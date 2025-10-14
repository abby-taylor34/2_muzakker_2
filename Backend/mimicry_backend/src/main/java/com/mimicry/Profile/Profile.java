package com.mimicry.Profile;

import com.mimicry.User.User;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

// THIS IS NOT YET MAPPED TO THE MIMICRY MAIN! CANNOT TEST UNTIL LATER

@Entity
@Table(name = "profile")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "player_id", nullable = false)
    private User player;
    private String status;             // ONLINE / OFFLINE
    private LocalDateTime lastActive;  // Last online timestamp
    private LocalDate joinDate;        // When the user joined
    private int totalKills = 0;
    private int totalGamesWon = 0;

    @ManyToMany
    @JoinTable(
            name = "user_friends",
            joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "friend_id")
    )
    private Set<User> friends = new HashSet<>();

    public Profile() {}

    public Profile(User player, String status, LocalDateTime lastActive, LocalDate joinDate) {
        this.player = player;
        this.status = status;
        this.lastActive = lastActive;
        this.joinDate = joinDate;
    }

    // Getters and Setters
    public Long getId() { return id; }

    public User getPlayer() { return player; }
    public void setPlayer(User player) { this.player = player; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getLastActive() { return lastActive; }
    public void setLastActive(LocalDateTime lastActive) { this.lastActive = lastActive; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    public Set<User> getFriends() { return friends; }
    public void setFriends(Set<User> friends) { this.friends = friends; }

    // NOT IMPLEMENTED SINCE THE GAME HAS NOT BEEN CREATED
    public int getTotalKills() { return totalKills; }
    public void setTotalKills(int totalKills) { this.totalKills = totalKills; }

    // NOT IMPLEMENTED SINCE THE GAME HAS NOT BEEN CREATED
    public int getTotalGamesWon() { return totalGamesWon; }
    public void setTotalGamesWon(int totalGamesWon) { this.totalGamesWon = totalGamesWon; }

    public int getMembershipDurationInDays() {
        return (int) ChronoUnit.DAYS.between(joinDate, LocalDate.now());
    }

}
