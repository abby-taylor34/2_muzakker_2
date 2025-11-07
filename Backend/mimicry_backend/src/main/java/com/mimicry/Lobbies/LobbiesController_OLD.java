//package com.mimicry.Lobbies;
//
//
//import com.mimicry.User.User;
//import com.mimicry.User.UserType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import com.mimicry.User.UserRepository;
//
//import java.net.URI;
//import java.util.List;
//import java.util.Optional;
//
///**
// * Author: Abby Taylor
// * Date: 10/03/2025
// *
// * LobbiesController acts as a RestController for intializing, editing, and deleting Lobbies objects
// * across our mySQL database. The Lobbies table is directly connected to the User table in the aspect of
// * the userId becoming the ownerId for the Lobbies object that is private in which they are assigned.
// */
//@RestController
//@RequestMapping("/lobbies")
//public class LobbiesController_OLD {
//    /**
//     * In order for the repositories to work together, they must be truly initialized within the program to
//     * exist and be able to be ran in the same application. This is done with the private final parameter
//     * and the initialzation of a LobbiesController with each repository.
//     *
//     * In the future, this would look the same for each file that relates to each other in some way.
//     * E.X.: com.mimicry.Beastiary would have Users table implemented this same way.
//     *
//     */
//    private final UserRepository userRepository;
//    private final LobbiesRepository lobbiesRepository;
//    public LobbiesController_OLD(UserRepository userRepository, LobbiesRepository lobbiesRepository) {
//        this.userRepository = userRepository;
//        this.lobbiesRepository = lobbiesRepository;
//    }
//
//    /**
//     * createLobby() creates a new public lobby within the mySQL lobbies table. This uses the public
//     * constructor provided in Lobbies.java and saves the newLobby to the lobbiesRepository.
//     *
//     * http://localhost:8080/lobbies PUT
//     *
//     * @return ResponseEntity String
//     */
//    @PostMapping("/{ownerId}")
//    public ResponseEntity<String> createLobby(@PathVariable Long ownerId) {
//        //check if this owner already owns ANY lobby (public or private)
//        if (lobbiesRepository.existsByOwnerId(ownerId)) {
//            return ResponseEntity.badRequest().body("User already owns a lobby");
//        }
//        //create a new public lobby using provided constructors in Lobbies.java
//        Lobbies newLobby = new Lobbies();
//        //make sure the private field is false
//        newLobby.setPrivate(false);
//        //make sure the public lobby
//        newLobby.setOwnerId(ownerId);
//        //set the owners user type to a lobby admin
//        User owner = userRepository.findById(ownerId)
//                .orElseThrow(() -> new RuntimeException("User not found, unable to make private room."));
//        owner.setType(UserType.LOBBY_ADMIN);
//        userRepository.save(owner);
//        //make sure the player exists in the lobby
//        newLobby.addPlayer();
//        //save the lobby to the repository
//        lobbiesRepository.save(newLobby);
//        //create a new URI location for the current lobby made
//        URI location =  URI.create("/lobbies/" + newLobby.getId());
//        //return a 201 created check and the body information
//        return ResponseEntity.created(location).body("New public lobby created! ID: " + newLobby.getId());
//    }
//
//    /**
//     * createPrivateLobby() creates a new private lobby using the provided constructor in Lobbies.java.
//     * For this to be created, there must be a provided ownerId which connects to a User object.
//     *
//     * http://localhost:8080/lobbies/private/{ownerId} POST
//     *
//     * @param ownerId
//     * @return ResponseEntity String
//     */
//    @PostMapping("/private/{ownerId}")
//    public ResponseEntity<String> createPrivateLobby(@PathVariable Long ownerId) {
//        //check if this owner already owns ANY lobby (public or private)
//        if (lobbiesRepository.existsByOwnerId(ownerId)) {
//            return ResponseEntity.badRequest().body("User already owns a lobby");
//        }
//        //find the owner in the userRepository to make sure they exist
//        User owner = userRepository.findById(ownerId)
//                .orElseThrow(() -> new RuntimeException("User not found, unable to make private room."));
//        owner.setType(UserType.LOBBY_ADMIN);
//        userRepository.save(owner);
//        //fetch the ownerId to assign it in a private Lobbies constructor
//        Lobbies lobby = new Lobbies(owner.getId());
//        //save the lobby to the repository
//        lobbiesRepository.save(lobby);
//        //make the URI location of the successful POST
//        URI location =  URI.create("/lobbies/private" + lobby.getId());
//        //return a 201 created check and the body information
//        return ResponseEntity.created(location).body("Private lobby successfully created! Lobby ID: " + lobby.getId() + " OwnerId: " + owner.getId() + " Owner username: " + owner.getUsername());
//    }
//
//    /**
//     * getAllLobbies() searches the lobbiesRepository and returns the list of all Lobbies found.
//     *
//     * http://localhost:8080/lobbies
//     *
//     * @return List of Lobbies
//     */
//    @GetMapping
//    public List<Lobbies> getAllLobbies() {
//        //return the List of all Lobbies objects
//        return lobbiesRepository.findAll();
//    }
//
//    /**
//     * joinLobby makes it so there is later implement to bring a player into a lobby. This uses
//     * an inputted lobbyCode that is used to find the lobby needed and add the player, checking to make sure
//     * that the playerCount isn't above four.
//     *
//     * http://localhost:8080/lobbies/jpin/{lobbyCode} POST
//     *
//     * @return ResponseEntity String
//     */
//    @GetMapping("/join/{lobbyCode}")
//    public ResponseEntity<String> joinLobby(@PathVariable int lobbyCode) {
//        //find the lobby by the code given within the repository
//        Lobbies lobby = lobbiesRepository.findByLobbyCode(lobbyCode);
//        //if the lobby exists and can add a player per checks
//        if (lobby != null && lobby.addPlayer()) {
//            //save the lobby to the repository
//            lobbiesRepository.save(lobby);
//            //print the success string with the amount of players present
//            return ResponseEntity.ok("Joined lobby! ID: " + lobby.getId() + "  Amount of players: " + lobby.getPlayerCount());
//        }
//        //if the lobby is not found or full, print the failure string
//        return ResponseEntity.badRequest().body("Lobby is full or not found.");
//    }
//
//    /**
//     * leaveLobby() makes it so there is later implement to have a player leave a lobby seamlessly on all ends.
//     * This uses an inputted LobbyCode to find the lobby needed and remove the player from so, checking is the lobby exists
//     * or not.
//     *
//     * http://localhost:8080/lobbies/leave/{lobbyCode}
//     *
//     * @param lobbyCode
//     * @return ResponseEntity String
//     */
//    @GetMapping("/leave/{lobbyCode}")
//    public ResponseEntity<String> leaveLobby(@PathVariable int lobbyCode) {
//        //find the lobby by the lobbyCode provided within the repository
//        Lobbies lobby = lobbiesRepository.findByLobbyCode(lobbyCode);
//        //if the lobby exists
//        if (lobby != null) {
//            //remove the player
//            lobby.removePlayer();
//            //save the lobby to the repository
//            lobbiesRepository.save(lobby);
//            //print the success string and how many players are left
//            return ResponseEntity.ok("You have left lobby " + lobby.getLobbyCode() + ". Amount of players: " + lobby.getPlayerCount());
//        }
//        //print out the failure stack if the lobby does not exist or another failure occurs
//        return ResponseEntity.badRequest().body("Lobby is not found.");
//    }
//
//    /**
//     * getPrivateRoomsByOwner() makes it so a specific private room owned by a specific User can be found.
//     * This takes in the ownerId and makes sure to filter out the possibilities and check it again the ownerId's
//     * present.
//     *
//     * http://localhost:8080/lobbies/private/{ownerId} GET
//     *
//     * @param ownerId
//     * @return List of private Lobbies
//     */
//    @GetMapping("/private/{ownerId}")
//    public List<Lobbies> getPrivateRoomsByOwner(@PathVariable Long ownerId) {
//        //returns the list of Lobbies in the repository that fit the private parameter and have the ownerId inputted present
//        return lobbiesRepository.findAll().stream()
//                .filter(l -> l.isPrivate() && ownerId.equals(l.getOwnerId()))
//                .toList();
//    }
//
//    /**
//     * getLobbies() gets a lobby by the specific lobbyCode someone recieves when making a Lobbies object
//     * in order for the frontend developers to make a search bar for lobbys in their pages
//     *
//     * @param lobbyCode
//     * @return ResponseEntity<Lobbies> object
//     */
//    @GetMapping("/{lobbyCode}")
//    public ResponseEntity<Lobbies> getLobbies(@PathVariable int lobbyCode) {
//        //find the lobby by using the findByLobbyCode method outlined in the repository
//        Lobbies found =  lobbiesRepository.findByLobbyCode(lobbyCode);
//        //if the lobby exists
//        if (found != null) {
//            //return the JSON object
//            return ResponseEntity.ok(found);
//        } else {
//            //if it doesn't exist, return whatever error code it throws
//            return ResponseEntity.badRequest().build();
//        }
//    }
//
//    /**
//     * getPrivateRooms() gets the list of filtered out Lobbies that are marked as private within
//     * the repository.
//     *
//     * http://localhost:8080/private GET
//     *
//     * @return List of private Lobbies
//     */
//    @GetMapping("/private")
//    public List<Lobbies> getPrivateRooms(){
//        //returns the List of filtered out private Lobbies
//        return lobbiesRepository.findAll().stream().filter(l -> l.isPrivate()).toList();
//    }
//
//    /**
//     * makePrivate() takes in a public room and sets the private parameter to true, as well as requests
//     * a ownerId to set as the owner since each private room requires an owner.
//     *
//     * http://locahost:8080/lobbies/{id}/makePrivate?ownerId=_ PUT
//     * NOTE: there cannot be spaces in the ownerId=_ part
//     *
//     * @param id
//     * @param ownerId
//     * @return ResponseEntity String
//     */
//    @PutMapping("/{id}/makePrivate")
//    public ResponseEntity<String> makePrivate(@PathVariable Long id, @RequestParam Long ownerId) {
//        //find the lobby by the Id given or throw an exception if not
//        Lobbies lobby = lobbiesRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Lobby not found"));
//        //make the lobby private
//        lobby.setPrivate(true);
//        //set the lobbies owner
//        lobby.setOwnerId(ownerId);
//        //add a player to reflect the owner present
//        lobby.addPlayer();
//        //save the lobby to the repository
//        lobbiesRepository.save(lobby);
//        //find the User associated with the ownerId
//        Optional<User> ownerUser = userRepository.findById(ownerId);
//        //print out the success string but also include the ownerId and the owner_username to reference properly
//        return ResponseEntity.ok("Lobby successfully made private! ID: " + lobby.getId() + "  OwnerId: " + ownerId + "  Owner username: " + ownerUser.get().getUsername());
//    }
//
//    /**
//     * makePublic() changes the room's private status to public and removes the owner's status from the room, however
//     * it keeps them in their due to them not leaving the room yet.
//     *
//     * http://localhost:8080/lobbies/{id}/makePublic PUT
//     *
//     * @param id
//     * @return ResponseEntity String
//     */
//    @PutMapping("/{id}/makePublic")
//    public ResponseEntity<String> makePublic(@PathVariable Long id) {
//        //find the lobby within the repository or throw an exception if not found
//        Lobbies lobby = lobbiesRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Lobby not found"));
//        //make the lobby public
//        lobby.setPrivate(false);
//        //make sure there is no specific owner for the public lobby
//        lobby.setOwnerId(null);
//        //save the lobby into the repository
//        lobbiesRepository.save(lobby);
//        //print the success string and the Id to reference later
//        return ResponseEntity.ok("Lobby successfully made public! ID: " + lobby.getId());
//    }
//
//    /**
//     * deletePublicLobby() finds a public lobby and deletes it by referencing the inputted id.
//     *
//     * http://localhost:8080/lobbies/public/{id} DELETE
//     *
//     * @param id
//     * @return ResponseEntity String
//     */
//    @DeleteMapping("/public/{id}")
//    public ResponseEntity<String> deletePublicLobby(@PathVariable Long id) {
//        //find the lobby in the repository if it exists by it's id or throw a exception if it doesn't exist
//        Lobbies lobby = lobbiesRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Lobby not found"));
//        //if the lobby is public
//        if (!lobby.isPrivate()) {
//            //delete the lobby from the repository
//            lobbiesRepository.deleteById(id);
//            //print the success string
//            return ResponseEntity.ok("Public lobby successfully deleted!");
//        }
//        //if failed, the lobby is either empty or does not exist
//        return ResponseEntity.ok("Lobby either doesn't exist or is private.");
//    }
//
//    /**
//     * deletePrivateLobby() deletes a lobby based on the given id and the ownerId since it is a private lobby.
//     * This makes it so both the lobby is gone but also the owner status so no error's occur.
//     *
//     * http://locahost:8080/lobbies/private/{id}/{ownerId} DELETE
//     *
//     * @param id
//     * @param ownerId
//     * @return ResponseEntity String
//     */
//    @DeleteMapping("/private/{id}/{ownerId}")
//    public ResponseEntity<String> deletePrivateLobby(@PathVariable Long id, @PathVariable Long ownerId) {
//        //find the lobby in the repository by it's inputted id or throw an exception if not found
//        Lobbies lobby = lobbiesRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Lobby not found"));
//        //if the lobby is private and the owner exists on the lobby schema
//        if (lobby.isPrivate() && ownerId.equals(lobby.getOwnerId())) {
//            //delete the lobby from the repository
//            lobbiesRepository.deleteById(id);
//            //print a success string
//            return ResponseEntity.ok("Private lobby successfully deleted!");
//        }
//        //if none run, print a failure string
//        return ResponseEntity.ok("Not authorized to delete lobby or is not private.");
//    }
//
//    /**
//     * deleteLobby() finds any lobby according to their OwnerId and LobbyId to delete it. It checks to make sure
//     * that the ownerId and lobbyId exist in the database and deletes by their lobbyId connected to the ownerId.
//     *
//     * @param ownerId
//     * @param ownerId
//     * @return ResponseEntity String
//     */
//    @DeleteMapping("/{ownerId}")
//    public ResponseEntity<String> deleteLobby(@PathVariable Long ownerId) {
//        //if the lobby doesn't exist by it's ownerId, make sure to give an error
//        if (!lobbiesRepository.existsByOwnerId(ownerId)) {
//            return ResponseEntity.badRequest().body("Owner Id not found.");
//        }
//        //find the Lobbies object in the repository by it's ownerId
//        Lobbies lobby = lobbiesRepository.findByOwnerId(ownerId)
//                .orElseThrow(() -> new RuntimeException("Lobby not found"));
//        //if the ownerId is attached to the lobby
//        if (ownerId.equals(lobby.getOwnerId())) {
//            //convert the id taken from the object
//            Long id = (long) lobby.getId();
//            //delete the lobby
//            lobbiesRepository.deleteById(id);
//            //return a success string
//            return ResponseEntity.ok("Lobby successfully deleted!");
//        }
//        //if the ownerId is not attached to the lobby, print a failure string
//        return ResponseEntity.badRequest().body("This lobby is not connected to " + ownerId + " ownerId. Please try again.");
//    }
//
//    /**
//     * deleteAllLobbies() is mainly used for testing purposes to wipe and empty the LobbiesRepository.
//     * Deletes all lobbies present in the LobbiesRepository but keeps the repository intact and present.
//     *
//     * http://localhost:8080/lobbies/masswipe DELETE
//     *
//     * @return String
//     */
//    @DeleteMapping("/masswipe")
//    public String deleteAllLobbies() {
//        //delete all Lobbies
//        lobbiesRepository.deleteAll();
//        //print success string
//        return "All lobbies deleted.";
//    }
//
//    /**
//     * NEW METHOD AS OF 10/30/2025
//     *
//     * This makes it so when a owner is no longer the owner of a room, their type get's reversed back to a normal
//     * user. For frontend purposes.
//     *
//     * @param ownerId
//     * @return
//     */
//    @PutMapping("/revertUserType")
//    public ResponseEntity<String> revertUserType(@RequestParam Long ownerId) {
//        User user = userRepository.findById(ownerId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//        user.setType(UserType.USER);
//        userRepository.save(user);
//        return ResponseEntity.ok("User type successfully reverted!");
//    }
//}
