package onetoone.Characters;

import onetoone.Items.Items;
import onetoone.Items.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/*
@Author: Abby Taylor
@Date: 9/24/2025

This file is based on the given files by Vivek. This controller serves the purpose and making sure the correct links
are active for the correct CRUD functions.
 */
@RestController
@RequestMapping("/characters")
//http://localhost:8080/characters
public class CharacterController {
    //the CharacterRepository connects directly
    @Autowired
    private CharacterRepository characterRepository;
    //the ItemRepository connects directly
    @Autowired
    private ItemRepository itemRepository;
    //set up the print Strings for the success and failure of adding aspects
    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    //GET all characters at http://localhost:8080/characters
    @GetMapping
    public List<Character> getAllCharacters() {
        return characterRepository.findAll();
    }

    //GET a character by the ID provided at http://localhost:8080/character/id
    @GetMapping("/{id}")
    public Character getCharacterById(@PathVariable int id) {
        return characterRepository.findById(id).orElse(null);
    }

    //POST a new character by encoding the JSON at http://localhost:8080/characters
    @PostMapping
    public String createCharacter(@RequestBody Character character) {
        if (character == null){
            return failure;
        }
        characterRepository.save(character);
        return success;
    }

    //PUT updated aspects to a character by encoding the JSON by their id at http://localhost:8080/characters/id
    @PutMapping("/{id}")
    public Character updateCharacter(@PathVariable int id, @RequestBody Character request) {
        Optional<Character> optionalCharacter = characterRepository.findById(id);
        if (optionalCharacter.isEmpty()) {
            return null;
        }

        Character character = optionalCharacter.get();
        character.setUsername(request.getUsername());
        character.setHealth(request.getHealth());
        character.setAttack(request.getAttack());
        character.setArmor(request.getArmor());

        return characterRepository.save(character);
    }

    //DELETE a character via their id at http://localhost:8080/character/id
    @DeleteMapping("/{id}")
    public String deleteCharacter(@PathVariable int id) {
        if (!characterRepository.existsById(id)) {
            return failure;
        }
        characterRepository.deleteById(id);
        return success;
    }

    //POST an item to a character via JSON encoding for Items at http://localhost:8080/characters/id/items
    @PostMapping("/{id}/items")
    public String addItemToCharacter(@PathVariable int id, @RequestBody Items item) {
        Optional<Character> optionalCharacter = characterRepository.findById(id);
        if (optionalCharacter.isEmpty()) {
            return failure;
        }

        Character character = optionalCharacter.get();
        character.addItem(item);
        characterRepository.save(character);

        return success;
    }

    //GET the items for a character via their id at http://localhost:8080/characters/id/items
    @GetMapping("/{id}/items")
    public List<Items> getItemsForCharacter(@PathVariable int id) {
        Optional<Character> optionalCharacter = characterRepository.findById(id);
        return optionalCharacter.map(Character::getItems).orElse(null);
    }
}



