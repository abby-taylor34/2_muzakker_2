package com.mimicry.Monster;

import jakarta.persistence.*;

/**
 * Represents a Monster entity in the database.
 * Maps to the "monster" table using JPA.
 * Contains fields for name, description, dropped item, and image paths.
 *
 * AUTHOR: ANNA HLUSAK
 */
@Entity
@Table(name = "monster")
public class Monster {

    /**
     * Primary key for the monster.
     * Value is generated automatically by the database.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique name of the monster.
     * Cannot be null and must be unique in the database.
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * Description of the monster.
     * Stored as TEXT to allow long entries.
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Item dropped or associated with the monster.
     */
    private String item;

    /**
     * Path or resource key for the monster's image.
     */
    private String beastImgPath;

    /**
     * Path or resource key for the item's image.
     */
    private String itemImgPath;

    /**
     * Default constructor required by JPA.
     */
    public Monster() { }

    /**
     * Full constructor for creating a Monster object.
     *
     * @param name Name of the monster
     * @param description Description of the monster
     * @param item Item dropped or carried by the monster
     * @param beastImgPath Path or key for monster image
     * @param itemImgPath Path or key for item image
     */
    public Monster(String name, String description, String item, String beastImgPath, String itemImgPath) {
        this.name = name;
        this.description = description;
        this.item = item;
        this.beastImgPath = beastImgPath;
        this.itemImgPath = itemImgPath;
    }

    // ------------------------------------------------------

    /**
     * Getters and Setters for all fields.
     * Used by JPA and frameworks like Spring Boot for data binding.
     */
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

    // ------------------------------------------------------

    /**
     * Static factory method to provide default monsters.
     * Useful for testing or initializing the database with sample data.
     *
     * NOTE: The image paths here are placeholders; they should be replaced
     * with actual resource identifiers or URLs in the frontend.
     *
     * @return An array of default Monster objects
     */
    public static Monster[] defaultMonsters() {
        return new Monster[] {
                new Monster(
                        "Stonehedge Golem",
                        "A large, ancient construct showing no mercy to those in its path.",
                        "Stone Arm | Weapon",
                        "stonehedgegolem_mob",
                        "stonehedgegolem_item"
                ),
                new Monster(
                        "Saber Tooth",
                        "A rat with sharp fangs that inflict poison damage upon hit.",
                        "Saber Fang | Weapon",
                        "sabertooth_mob",
                        "sabertooth_item"
                ),
                new Monster(
                        "Waypoint Critter",
                        "A fast-moving, alien-like critter with unknown origins.",
                        "Waypoint | Interactive",
                        "waypoint_mob",
                        "waypoint_item"
                )
<<<<<<< HEAD
                new Monster(
                        "Mr. Frog",
                        "A very cold frog tends to skip leg day more times than desirable.",
                        "Iceballs | Weapon",
                        "mrfrog_mob",
                        "stonehedgegolem_item"
                )
=======
>>>>>>> 4f949b4b97b63d6df557e1598552659026e50920
        };
    }
}
