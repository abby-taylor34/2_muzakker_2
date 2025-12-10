package com.mimicry.User;

import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.Notifications.UserNotificationRepository;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Author: Abby Taylor
 * Date: 10/30/2025 (added the UserType implementation)
 *
 * The public UserController class deals with the implementation of CRUD for the existing com.mimicry.com.mimicry.Lobbies.Lobbies.User table.
 * All aspects of the com.mimicry.com.mimicry.Lobbies.Lobbies.User class are implemented here for their seperate functions.
 * This is seen as a RestController for now until the implementation of Websockets for our game, and the current
 * url to access more base level stuff is http://localhost:8080/user when using Postman.
 *
 * Implementation of the Websockets is coming soon!
 */
@RestController
@RequestMapping("/user")
public class UserController {
    /**
     * The UserRepository is autowired to this Controller class so we can access the repository functions
     * for finding, deleting, and saving users.
     */
    private final UserRepository userRepository;

    /**
     * Added by Anna. Connects the profile repository and within the addUser command, allows a new profile for
     * the respective user to be created. While it once utilized the UserRepository directly, now the UserService as shown
     * below directly calls for the UserRepository within its class.
     */
    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserNotificationRepository userNotificationRepository;

    /**
     * Added by Anna. Connects the user object to the UserService so each of the user's get a Profile.
     */
    private final UserService userService;

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    /**
     * Both of these string objects exist as good shortcuts for our methods for checking is the
     * username or email already exists during com.mimicry.com.mimicry.Lobbies.Lobbies.User signup.
     */
    private final String username_exists = "Username already exists!";
    private final String email_exists = "Email already exists!";

    /**
     * addUser takes in a JSON body for a com.mimicry.com.mimicry.Lobbies.Lobbies.User object in the format of below:
     * {
     *     "username" : __
     *     "email" : __
     *     "password": __
     * }
     *
     * In addUser exists the simple checks to see if the username already exists or the email already exists
     * when signing up.
     *
     * http://localhost:8080/user POST
     *
     * @param user
     * @return ResponseEntity string for success or failure
     */
    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody User user){
        //if the userRepository already has the username listed in the com.mimicry.com.mimicry.Lobbies.Lobbies.User input
        if (userRepository.existsByUsername(user.getUsername())) {
            //return that the username already exists due to uniqueness
            return ResponseEntity.badRequest().body(username_exists);
        }
        //if the userRepository already has the email listed
        if (userRepository.existsByEmail(user.getEmail())) {
            //return that the email already exists due to uniqueness
            return ResponseEntity.badRequest().body(email_exists);
        }

        try {
            //create a new UserService for the user
            User newUser = userService.createUser(user);

            //make the URI location of the newly created User (e.g. /user/{id})
            URI location = URI.create("/user/" + newUser.getId());
            //return 201 created check
            return ResponseEntity
                    .created(location)
                    .body("User has been created successfully! ID: " + newUser.getId());
        } catch (Exception e) {
            //if bad, give back the badRequest
            return ResponseEntity.badRequest().body("Failed to create user: " + e.getMessage());
        }
    }

    /**
     * updateUser takes in the same JSON body as the addUser function but with an update field(s) based on their
     * unique id.
     *
     * In updateUser exists simple checks to make sure that the username or email changed doesn't
     * already exist in the system. There is also a check and increment for the times the user's
     * username might be changed based on if the username was different after updating.
     *
     * http://localhost:8080/user/{id} PUT
     *
     * @param id
     * @param updatedUser
     * @return ResponseEntity string for success of failure
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody User updatedUser){
        //find the existing user by finding the id given
        User existingUser = userRepository.findById(id).orElse(null);
        //if the existingUser is empty ot doesn't exist
        if (existingUser == null){
            //return the string saying it doesn't exist
            return ResponseEntity.badRequest().body("User does not exist.");
        }
        //if the repository detects that the inputted username matches a com.mimicry.com.mimicry.Lobbies.Lobbies.User without the same id
        if (userRepository.existsByUsernameAndIdNot(updatedUser.getUsername(), id)){
            //return that the username already exists
            return ResponseEntity.badRequest().body(username_exists);
        }
        //if the repository detects that the inputted email matches a com.mimicry.com.mimicry.Lobbies.Lobbies.User without the same id
        if (userRepository.existsByEmailAndIdNot(updatedUser.getEmail(), id)){
            //return that the email already exists
            return ResponseEntity.badRequest().body(email_exists);
        }
        //if the existing user's username doesn't equal the updated user's username
        if (!existingUser.getUsername().equals(updatedUser.getUsername())){
            //increment and store the times_user_changes field in the user object
            existingUser.setTimes_user_changes(existingUser.getTimes_user_changes() + 1);
        }
        //update the fields given
        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPassword(updatedUser.getPassword());
        //save the user back to the repository
        userRepository.save(existingUser);
        //return the success string
        return ResponseEntity.ok("User has been updated successfully!");
    }

    /**
     * getAllUsers finds every user within the repository and prints them in List format.
     *
     * http://localhost:8080/user GET
     * @return the list of all com.mimicry.com.mimicry.Lobbies.Lobbies.User's
     */
    @GetMapping
    public List<User> getAllUsers(){
        //use the userRepository to find all users in a List format
        return userRepository.findAll();
    }

    /**
     * getUserById finds the user specified within the repository and prints them in the console.
     *
     * http://localhost:8080/user/{id} GET
     * @param id
     * @return a com.mimicry.com.mimicry.Lobbies.Lobbies.User object if found or failure if not
     */
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id){
        //use the userRepository to find the user by their id or null output if not found
        return userRepository.findById(id).orElse(null);
    }

    /**
     * getUserByUsername() gets the User's information via their unique username. This was implemented
     * at the request of out Frontend developers.
     *
     * @param username
     * @return ResponseEntity
     */
    @GetMapping("/byUser/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable("username") String username){
        return userRepository.findByUsername(username)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "User not found: " + username)));
    }

    /**
     * deleterUserById finds the user specified and removes them from the repository.
     *
     * http://locahost:8080/user/{id} DELETE
     *
     * @param id
     * @return ResponseEntity success or failure string
     */
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<String> deleteUserById(@PathVariable Long id){
        if (!userRepository.existsById(id)) {
            return ResponseEntity.badRequest().body("User does not exist.");
        }

        // Find the profile for this user
        Profile profile = profileRepository.findByPlayerId(id);
        if (profile == null) {
            return ResponseEntity.badRequest().body("Profile does not exist.");
        }

        Long profileId = profile.getId();

        // Delete related notifications
        userNotificationRepository.deleteByProfile_Id(profileId);

        // Delete the profile
        profileRepository.delete(profile);

        // Delete the user
        userRepository.deleteById(id);

        return ResponseEntity.ok("User has been deleted successfully!");
    }



    /**
     * deleteAllUsers mass wipes all user objects from the database in one go. This function is mainly used for
     * testing purposes to give a clean slate for every test round.
     *
     * http://localhost:8080/user/masswipe DELETE
     *
     * @return ResponseEntity success or failure string
     */
    @DeleteMapping("/masswipe")
    public ResponseEntity<String> deleteAllUsers(){
        //try to delete all users from the repository and print a success string
        try{
            userRepository.deleteAll();
            return ResponseEntity.ok("All users have been deleted successfully!");
        }
        //catch the exception if not and print the failure string
        catch (Exception e) {
            return  ResponseEntity.badRequest().body("Failed to delete all users!");
        }
    }

    /**
     * isAdmin checks to see if the user exists and if they are currently marked as ADMIN type.
     * If the user is not marked as the ADMIN type, the function marks the user as an ADMIN
     *
     * http://localhost:8080/{id}/isAdmin PUT
     *
     * @param id
     * @return ResponseEntity success or failure string
     */
    @PutMapping("/{id}/isAdmin")
    public ResponseEntity<String> isAdmin(@PathVariable Long id){
        //find is the user exists in the repository or null if they don't
        User adminUser =  userRepository.findById(id).orElse(null);
        //if the user doesn't exist
        if (adminUser == null){
            //print the failure string
            return ResponseEntity.badRequest().body("User does not exist.");
        }
        //if the user is already an admin
        if (adminUser.getType() == UserType.ADMIN){
            //state that they are an admin already
            return ResponseEntity.ok("User is already an admin.");
        }
        //set the user's type to be an admin
        adminUser.setType(UserType.ADMIN);
        //save the user in the repository
        userRepository.save(adminUser);
        //print the success string
        return ResponseEntity.ok("User has been changed to admin.");
    }

    /**
     * isNotAdmin finds if the user given to check exists, is an admin user, and if so, they change
     * their Notifications type to be a USER
     *
     * http://localhost:8080/{id}/isNotAdmin PUT
     *
     * @param id
     * @return ResponseEntity success or failure string
     */
    @PutMapping("/{id}/isNotAdmin")
    public ResponseEntity<String> isNotAdmin(@PathVariable Long id){
        //find the user in the repository or null if it doesn't exist
        User notAdminUser =  userRepository.findById(id).orElse(null);
        //if the user does not exist
        if (notAdminUser == null){
            //print the failure string
            return ResponseEntity.badRequest().body("User does not exist.");
        }
        //if the user is already not an admin
        if (notAdminUser.getType() != UserType.ADMIN){
            //state that they are already not an admin
            return ResponseEntity.badRequest().body("User is already not an admin.");
        }
        //set the user's type to user
        notAdminUser.setType(UserType.USER);
        //save the user to the repository
        userRepository.save(notAdminUser);
        //print the success string
        return ResponseEntity.ok("User has been changed to notAdmin.");
    }
}
