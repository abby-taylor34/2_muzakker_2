package onetoone.Characters;

import jakarta.persistence.*;
import onetoone.Items.Items;

import java.util.ArrayList;
import java.util.List;

/*
@Author: Abby Taylor
@Date: 9/24/2025

This is a file based on the structure provided by Vivek in the tutorials-springboot_unit2_1_onetoone.
In this file, we define the object Character that is within the table "characters". Each object has a username, unique ID,
health level, attack stat, and defense stat which could be seen as an armor class.
There are generic constructors and getter/setters.
 */

@Entity
//the table name is "characters" and the table is unique based on the character_username to avoid duplicates
@Table(name = "characters", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"character_username"})
})
/*
In this class we have the constructors and getter/setters for each variable.
 */
public class Character {
    //character_id is used as a identifier for each character incrementing by 1 each new entry
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int character_id;
    //affirms the character_username column is truly unique to avoid redundant entries
    @Column (nullable = false, unique = true)
    private String character_username;
    //all other variables used in a Character object
    private int character_health;
    private int character_attack;
    private int character_defence;
    //each Character can have many Items objects, which are stored in a ArrayList which are identified based on a specific owner
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Items> items = new ArrayList<>();
    //constructs the character object with the certain variables
    public Character(String username, int health, int attack, int defence) {
        this.character_username = username;
        this.character_health = health;
        this.character_attack = attack;
        this.character_defence = defence;
        this.items = new ArrayList<>();
    }
    //getter for character_id
    public int getId(){
        return this.character_id;
    }
    //empty constructur for the Character object
    public Character() {}
    //getter for character_username
    public String getUsername(){
        return character_username;
    }
    //setter for character_username
    public void setUsername (String username){
        this.character_username = username;
    }
    //getter for character_health
    public int getHealth() {
        return character_health;
    }
    //setter for character_health
    public void setHealth(int health){
        this.character_health = health;
    }
    //getter for character_attack
    public int getAttack(){
        return character_attack;
    }
    //setter for character_attack
    public void setAttack(int attack){
        this.character_attack = attack;
    }
    //getter for character_defence
    public int getArmor() {
        return character_defence;
    }
    //setter for character_defence
    public void setArmor(int defence){
        this.character_defence = defence;
    }
    //getter for the list of items
    public List<Items> getItems() {
        return items;
    }
    //2-in-1 function to add the item to the list and set the owner to the character defined
    public void addItem(Items item) {
        items.add(item);
        item.setOwner(this);  // keep relationship in sync
    }
    //2-in-1 function to remove the item from the list and set the owner back to null
    public void removeItem(Items item) {
        items.remove(item);
        item.setOwner(null);
    }
}
