package com.mimicry.Beastiary;

import com.mimicry.User.User;
import com.mimicry.Monster.Monster;
import jakarta.persistence.*;

/**
 * Represents an entry in a player's Beastiary.
 * Each entry tracks a specific monster and how many times the player has defeated it.
 * Maps to the "beastiary" table in the database using JPA.
 *
 * AUTHOR: ANNA HLUSAK
 */
@Entity
@Table (name = "beastiary")
public class Beastiary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Reference the User entity to know which player owns this entry.
     */
    @ManyToOne
    @JoinColumn(name = "player_id", nullable = false)
    private User player;

    /**
     * Reference the com.mimicry.Monster entity to know which monster this entry is for
     */
    @ManyToOne
    @JoinColumn(name = "monster_id", nullable = false)
    private Monster monster;

    /**
     * Tracks the kill count for each respective beast.
     */
    @Column(name = "kill_count")
    private int killCount = 0;

    public Beastiary() {}

    /**
     * Creates a Beastiary entry for a given player and monster.
     * Initializes the kill count to 0.
     *
     * @param player The player who owns this entry
     * @param monster The monster being tracked
     */
    public Beastiary(User player, Monster monster) {
        this.player = player;
        this.monster = monster;
        this.killCount = 0;
        }

    /**
     * Getters and Setters for all fields.
     * Used by JPA and frameworks like Spring Boot for data binding.
     */
    public Long getId() { return id; }
    public User getPlayer() { return player; }
    public void setPlayer(User player) { this.player = player; }

    public Monster getMonster() { return monster; }
    public void setMonster(Monster monster) { this.monster = monster; }

    public int getKillCount() { return killCount; }
    public void setKillCount(int killCount) { this.killCount = killCount; }

    public void incrementKillCount() { this.killCount += 1; }
}