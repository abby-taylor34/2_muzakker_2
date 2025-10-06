package com.mimicry.Monster;

import jakarta.persistence.*;

@Entity
@Table(name = "monster")
public class Monster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String item;
    private String beastImgPath;
    private String itemImgPath;

    public Monster() { }

    public Monster(String name, String description, String item, String beastImgPath, String itemImgPath) {
        this.name = name;
        this.description = description;
        this.item = item;
        this.beastImgPath = beastImgPath;
        this.itemImgPath = itemImgPath;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public String getBeastImgPath() { return beastImgPath; }
    public void setBeastImgPath(String beastImgPath) { this.beastImgPath = beastImgPath; }

    public String getItemImgPath() { return itemImgPath; }
    public void setItemImgPath(String itemImgPath) { this.itemImgPath = itemImgPath; }

    // Static factory method to populate default monsters
    // PHOTO PATHS ARE PLACEHOLDERS!!
    public static Monster[] defaultMonsters() {
        return new Monster[] {
                new Monster(
                        "Stonehedge Golem",
                        "(GOLEM DESCRIPTION HERE)",
                        "Stone Arm | Weapon",
                        "/images/golem.png",
                        "/images/stone_fragment.png"
                ),
                new Monster(
                        "Saber Tooth",
                        "(SABER TOOTH DESCRIPTION HERE)",
                        "Saber Fang | Weapon",
                        "/images/saber_tooth.png",
                        "/images/saber_fang.png"
                ),
                new Monster(
                        "Waypoint Critter",
                        "(WAYPOINT CRITTER DESCRIPTION HERE)",
                        "Waypoint | Interactive",
                        "/images/waypoint_critter.png",
                        "/images/waypoint_interactive.png"
                )
        };
    }
}
