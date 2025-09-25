package coms309.people;

import org.springframework.web.bind.annotation.*;


import java.util.*;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

/*
Second edition of this file...
@author Abby Taylor
@date 9/7/2025 (last edited)

This file contains the controller for showcasing from Vivek Bengre, but it also contains
a custom controller for controlling, editing, and storing inventories for
various "characters". The use of this controller is something that could be updated and
expanded upon in the future development of our game.
 */
@RestController
public class PeopleController {

    // Note that there is only ONE instance of PeopleController in 
    // Springboot system.
    HashMap<String, Person> peopleList = new  HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the people in the list and returns it in JSON format
    // This controller takes no input. 
    // Springboot automatically converts the list to JSON format 
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/people")
    public  HashMap<String,Person> getAllPersons() {
        return peopleList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a person object and 
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // in this case because of @ResponseBody
    // Note: To CREATE we use POST method
    @PostMapping("/people")
    public  String createPerson(@RequestBody Person person) {
        System.out.println(person);
        peopleList.put(person.getFirstName(), person);
        return "New person "+ person.getFirstName() + " Saved";
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the person from the HashMap.
    // springboot automatically converts Person to JSON format when we return it
    // in this case because of @ResponseBody
    // Note: To READ we use GET method
    @GetMapping("/people/{firstName}")
    public Person getPerson(@PathVariable String firstName) {
        Person p = peopleList.get(firstName);
        return p;
    }

    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "name"
    // returns all names that contains value passed to the key "name"
    @GetMapping("/people/contains")
    public List<Person> getPersonByParam(@RequestParam("name") String name) {
        List<Person> res = new ArrayList<>();
        for (Person p : peopleList.values()) {
            if (p.getFirstName().contains(name) || p.getLastName().contains(name))
                res.add(p);
        }
        return res;
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the person from the HashMap and modify it.
    // Springboot automatically converts the Person to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // in this case because of @ResponseBody
    // Note: To UPDATE we use PUT method
    @PutMapping("/people/{firstName}")
    public Person updatePerson(@PathVariable String firstName, @RequestBody Person p) {
        peopleList.replace(firstName, p);
        return peopleList.get(firstName);
    }

    // UPDATE using RequestParam and ResponseBody with alternate style of declaring params
    @PutMapping(
            value="/people",
            params = { "firstName" }
    )
    public Person updatePerson2(@RequestParam("firstName") String firstName, @RequestBody Person p) {
        peopleList.replace(firstName, p);
        return peopleList.get(firstName);
    }

    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // in this case because of @ResponseBody
    // Note: To DELETE we use delete method

    @DeleteMapping("/people/{firstName}")
    public HashMap<String, Person> deletePerson(@PathVariable String firstName) {
        peopleList.remove(firstName);
        return peopleList;
    }
}

/*
This class is for the inventory class setup.
Within there will be the builder and the get functions.
 */
class InventoryResponse{
    //create the two private instances for player and items
    private String player;
    private List<String> items;

    //constructor for the player and their inventory
    public InventoryResponse(String player, List<String> items) {
        this.player = player;
        this.items = items;
    }

    //get the player name
    public String getPlayer() {
        return player;
    }

    //get the items list
    public List<String> getItems() {
        return items;
    }
}

/*
This is the rest controller used for building the inventory. Within are functions for
getting all inventories, getting one players, adding to a players, and deleting from a players.
 */
@RestController
@RequestMapping("/inventory")
class InventoryController {
    //the final inventory parameter for all
    private final Map<String, List<String>> inventories = new HashMap<>();

    // GET all inventories for all players
    @GetMapping("/all") //http://localhost:8080/inventory/all
    public List<InventoryResponse> getAllInventories() {
        //create new ArrayList for all players inventories
        List<InventoryResponse> all = new ArrayList<>();
        //for all entries in the inventories list declared above
        for (Map.Entry<String, List<String>> entry : inventories.entrySet()) {
            //add all entries into the new ArrayList
            all.add(new InventoryResponse(entry.getKey(), entry.getValue()));
        }
        //return the ArrayList
        return all;
    }

    // GET inventory for one player and their items
    @GetMapping("/{player}") //http://localhost:8080/inventory/player
    public InventoryResponse getInventory(@PathVariable String player) {
        //create a new item list for the player
        List<String> items = inventories.getOrDefault(player, new ArrayList<>());
        //return the inventory for said player
        return new InventoryResponse(player, items);
    }

    // POST add item to a players inventory
    @PostMapping("/{player}/{item}") //http:localhost:8080/inventory/player/item
    public InventoryResponse addItem(@PathVariable String player, @PathVariable String item) {
        //if the player is absent, add them with their own inventory list
        inventories.putIfAbsent(player, new ArrayList<>());
        //get the player's array and add the item to the array
        inventories.get(player).add(item);
        //return the inventory
        return new InventoryResponse(player, inventories.get(player));
    }

    // DELETE remove item from a players inventory
    @DeleteMapping("/{player}/{item}") //http://localhost:8080/inventory/player/item
    public InventoryResponse removeItem(@PathVariable String player, @PathVariable String item) {
        //get the players inventory
        List<String> items = inventories.get(player);
        //if there is the item
        if (items != null) {
            //remove it from the list
            items.remove(item);
        }
        //return the new list with the deleted item gone
        return new InventoryResponse(player, inventories.getOrDefault(player, new ArrayList<>()));
    }
}

