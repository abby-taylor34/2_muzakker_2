package onetoone.Items;

import onetoone.Characters.Character;
import onetoone.Characters.CharacterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/*
@Author: Abby Taylor
@Date: 9/24/2025

This file is based on the example file given by Vivek.
In this file, we define the links for all the Items object functions in CRUD through Postman.
 */
@RestController
//http://localhost:8080/items
@RequestMapping("/items")
public class ItemController {
    //the ItemRepository connects directly
    @Autowired
    private ItemRepository itemRepository;
    //the CharacterRepository connects directly
    @Autowired
    private CharacterRepository characterRepository;
    //produces the Strings for success or failure of item population
    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    //GET all items at http://localhost:8080/items
    @GetMapping
    List<Items> getAllItems() {
        return itemRepository.findAll();
    }

    //GET the item by it's id at http://localhost:8080/items/id
    @GetMapping("/{id}")
    Items getItemById(@PathVariable int id) {
        return itemRepository.findById(id).orElse(null);
    }

    //POST a new item by encoding it in JSON via http://localhost:8080/items
    @PostMapping
    String createItem(@RequestBody Items item) {
        if (item == null) return failure;
        itemRepository.save(item);
        return success;
    }

    //PUT updated information by encoding it in JSON via http://localhost:8080/items/id
    @PutMapping("/{id}")
    Items updateItem(@PathVariable int id, @RequestBody Items request) {
        Optional<Items> optionalItem = itemRepository.findById(id);
        if (optionalItem.isEmpty()) return null;

        Items item = optionalItem.get();
        item.setName(request.getName());
        item.setType(request.getType());
        item.setDamage(request.getDamage());
        item.setHealth(request.getHealth());

        return itemRepository.save(item);
    }

    //DELETE an item via it's id identifier using http://localhost:8080/items/id
    @DeleteMapping("/{id}")
    String deleteItem(@PathVariable int id) {
        if (!itemRepository.existsById(id)) return failure;
        itemRepository.deleteById(id);
        return success;
    }

    //PUT an item to a character by assigning it via the item id and the character id
    //http://localhost:8080/itemId/assign/characterId
    @PutMapping("/{itemId}/assign/{characterId}")
    String assignItemToCharacter(@PathVariable int itemId, @PathVariable int characterId) {
        Optional<Items> optionalItem = itemRepository.findById(itemId);
        Optional<Character> optionalCharacter = characterRepository.findById(characterId);

        if (optionalItem.isEmpty() || optionalCharacter.isEmpty()) return failure;

        Items item = optionalItem.get();
        Character character = optionalCharacter.get();

        item.setOwner(character);
        itemRepository.save(item);

        return success;
    }

    //PUT an item back without a owner by unassigning it via the item id and the character id
    //http://localhost:8080/itemId/unassign
    @PutMapping("/{itemId}/unassign")
    String unassignItem(@PathVariable int itemId) {
        Optional<Items> optionalItem = itemRepository.findById(itemId);
        if (optionalItem.isEmpty()) return failure;

        Items item = optionalItem.get();
        item.setOwner(null);
        itemRepository.save(item);

        return success;
    }
}


