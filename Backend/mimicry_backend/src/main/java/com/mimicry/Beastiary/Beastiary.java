package com.mimicry.Beastiary;

import com.mimicry.User.User;
import com.mimicry.Monster.Monster;
import jakarta.persistence.*;

@Entity
@Table (name = "beastiary")
public class Beastiary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reference the User entity to know which player owns this entry
    @ManyToOne
    @JoinColumn(name = "player_id", nullable = false)
    private User player;

    // Reference the com.mimicry.Monster entity to know which monster this entry is for
    @ManyToOne
    @JoinColumn(name = "monster_id", nullable = false)
    private Monster monster;

    @Column(name = "kill_count")
    private int killCount = 0;

    public Beastiary() {}

    public Beastiary(User player, Monster monster) {
        this.player = player;
        this.monster = monster;
        this.killCount = 0;
        }

    public Long getId() { return id; }
    public User getPlayer() { return player; }
    public void setPlayer(User player) { this.player = player; }

    public Monster getMonster() { return monster; }
    public void setMonster(Monster monster) { this.monster = monster; }

    public int getKillCount() { return killCount; }
    public void setKillCount(int killCount) { this.killCount = killCount; }

    public void incrementKillCount() { this.killCount += 1; }
}