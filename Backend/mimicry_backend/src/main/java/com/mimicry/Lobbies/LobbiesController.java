package com.mimicry.Lobbies;


import com.mimicry.User.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.mimicry.User.UserRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/lobbies")
public class LobbiesController {
    private final UserRepository userRepository;
    private final LobbiesRepository lobbiesRepository;

    public LobbiesController(UserRepository userRepository, LobbiesRepository lobbiesRepository) {
        this.userRepository = userRepository;
        this.lobbiesRepository = lobbiesRepository;
    }

    @PostMapping
    public Lobbies createLobby() {
        Lobbies newLobby = new Lobbies();
        return lobbiesRepository.save(newLobby);
    }

    @PostMapping("/private/{ownerId}")
    public Lobbies createPrivateLobby(@PathVariable Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("com.mimicry.com.mimicry.Lobbies.Lobbies.User not found"));
        Lobbies lobby = new Lobbies(owner.getId());
        return lobbiesRepository.save(lobby);
    }

    @GetMapping
    public List<Lobbies> getAllLobbies() {
        return lobbiesRepository.findAll();
    }

    // --- Join Lobby by Code ---
    @PostMapping("/join/{code}")
    public String joinLobby(@PathVariable int code) {
        Lobbies lobby = lobbiesRepository.findByLobbyCode(code);
        if (lobby != null && lobby.addPlayer()) {
            lobbiesRepository.save(lobby);
            return "Joined successfully!";
        }
        return "Lobby full or not found.";
    }

    // --- Leave Lobby by Code ---
    @PostMapping("/leave/{code}")
    public String leaveLobby(@PathVariable int code) {
        Lobbies lobby = lobbiesRepository.findByLobbyCode(code);
        if (lobby != null) {
            lobby.removePlayer();
            lobbiesRepository.save(lobby);
            return "Left lobby.";
        }
        return "Lobby not found.";
    }

    // Get private room by ownerId
    @GetMapping("/private/{ownerId}")
    public List<Lobbies> getPrivateRoomsByOwner(@PathVariable Long ownerId) {
        return lobbiesRepository.findAll().stream()
                .filter(l -> l.isPrivate() && ownerId.equals(l.getOwnerId()))
                .toList();
    }

    @GetMapping("/private")
    public List<Lobbies> getPrivateRooms(){
        return lobbiesRepository.findAll().stream().filter(l -> l.isPrivate()).toList();
    }

    // Update a lobby (replace with request body)
    @PutMapping("/{id}")
    public Lobbies updateLobby(@PathVariable Long id, @RequestBody Lobbies updatedLobby) {
        Optional<Lobbies> existing = lobbiesRepository.findById(id);
        if (existing.isPresent()) {
            Lobbies lobby = existing.get();
            lobby.setOwnerId(updatedLobby.getOwnerId());
            lobby.setPrivate(updatedLobby.isPrivate());
            lobby.setPlayerCount(updatedLobby.getPlayerCount());
            return lobbiesRepository.save(lobby);
        }
        throw new RuntimeException("Lobby not found");
    }

    // Change public → private
    @PutMapping("/{id}/makePrivate")
    public Lobbies makePrivate(@PathVariable Long id, @RequestParam Long ownerId) {
        Lobbies lobby = lobbiesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));
        lobby.setPrivate(true);
        lobby.setOwnerId(ownerId);
        lobby.addPlayer();
        return lobbiesRepository.save(lobby);
    }

    // Change private → public
    @PutMapping("/{id}/makePublic")
    public Lobbies makePublic(@PathVariable Long id) {
        Lobbies lobby = lobbiesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));
        lobby.setPrivate(false);
        lobby.setOwnerId(null); // no specific owner for public lobby
        return lobbiesRepository.save(lobby);
    }

    // Delete public lobby by roomId
    @DeleteMapping("/public/{id}")
    public String deletePublicLobby(@PathVariable Long id) {
        Lobbies lobby = lobbiesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));
        if (!lobby.isPrivate()) {
            lobbiesRepository.deleteById(id);
            return "Public lobby deleted.";
        }
        return "Lobby is private, cannot delete here.";
    }

    // Delete private lobby by roomId + ownerId
    @DeleteMapping("/private/{id}/{ownerId}")
    public String deletePrivateLobby(@PathVariable Long id, @PathVariable Long ownerId) {
        Lobbies lobby = lobbiesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lobby not found"));
        if (lobby.isPrivate() && ownerId.equals(lobby.getOwnerId())) {
            lobbiesRepository.deleteById(id);
            return "Private lobby deleted.";
        }
        return "Not authorized or not private.";
    }

    // Delete ALL lobbies
    @DeleteMapping("/masswipe")
    public String deleteAllLobbies() {
        lobbiesRepository.deleteAll();
        return "All lobbies deleted.";
    }
}
