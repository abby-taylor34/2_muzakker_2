package Lobbies;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lobbies")
public class LobbiesController {
    @Autowired
    LobbiesRepository lobbiesRepository;

    @PostMapping
    public Lobbies createLobby() {
        Lobbies newLobby = new Lobbies();
        return lobbiesRepository.save(newLobby);
    }

    @PostMapping("/private")
    public Lobbies createPrivateLobby(@PathVariable Long ownerId) {
        Lobbies newPrivateLobby = new Lobbies(ownerId);
        return lobbiesRepository.save(newPrivateLobby);
    }

    @GetMapping
    public List<Lobbies> getAllLobbies() {
        return lobbiesRepository.findAll();
    }

    @GetMapping("/private")
    public List<Lobbies> getAllPrivateLobbies() {
        //implement
    }

    //GetMapping for the private room owned by specific owner

    //PutMapping for updating a room

    //PutMapping for changing the status of a room from public to private

    //PutMapping for changing the status of a room from private to public

    //DeleteMapping for a public room by it's own roomId

    //DeleteMapping for a private room by it's roomId and it's ownerId

    //DeleteMapping for all rooms in the list
}
