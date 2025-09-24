package onetoone.Items;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import onetoone.Characters.Character;

/*
@Author: Abby Taylor
@Date: 9/24/2025

This file is based on the file provided by Vivek.
In this file the constructors and getter/setters for the Items object are present. We define the Items object which can be found
via the "items" table in the mySQL connect.
 */
@Entity
public class Items {
    //makes the unique identifier for the item which increments by one for each added
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int item_id;   // now int
    //creates the rest of the variables needed for the Item object
    private String item_name;
    private String item_type;
    private int item_damage;
    private int item_health;
    //there can be many items to one character which are joined in mySQL via the character_id aspect
    @ManyToOne
    @JoinColumn(name = "character_id")
    @JsonIgnore
    private Character owner;

    //empty constructor for the Items object
    public Items() {}
    //intializes the Items object via inputted data on Json
    public Items(String name, String type, int damage, int health) {
        this.item_name = name;
        this.item_type = type;
        this.item_damage = damage;
        this.item_health = health;
    }

    //gets the ID of the item via item_id
    public int getId() {
        return item_id;
    }
    //gets the name of the item via item_name
    public String getName() {
        return item_name;
    }
    //sets the name of the item via item_name
    public void setName(String name) {
        this.item_name = name;
    }
    //gets the type of the item via item_type
    public String getType() {
        return item_type;
    }
    //sets the type of the item via item_type
    public void setType(String type) {
        this.item_type = type;
    }
    //gets the damage of the item via item_damage
    public int getDamage() {
        return item_damage;
    }
    //sets the damage of the item via item_damage
    public void setDamage(int damage) {
        this.item_damage = damage;
    }
    //gets the health of the item via item_health
    public int getHealth() {
        return item_health;
    }
    //sets the health of the item via item_health
    public void setHealth(int health) {
        this.item_health = health;
    }
    //gets the owner of the item via the owner item
    public Character getOwner() {
        return owner;
    }
    //sets the owner via the owner item set during relations
    public void setOwner(Character owner) {
        this.owner = owner;
    }
}


