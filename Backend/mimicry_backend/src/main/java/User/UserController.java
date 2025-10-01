package User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserRepository userRepository;

    private final String username_exists = "Username already exists!";
    private final String email_exists = "Email already exists!";

    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody User user){
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body(username_exists);
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body(email_exists);
        }

        try{
            User newUser = userRepository.save(user);
            return ResponseEntity.ok("User has been created successfully! ID: "+ newUser.getId());
        }catch (Exception e){
            return ResponseEntity.badRequest().body("Failed to create user: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody User updatedUser){
        User existingUser = userRepository.findById(id).orElse(null);
        if (existingUser == null){
            return ResponseEntity.badRequest().body("User does not exist.");
        }

        if (userRepository.existsByUsernameAndIdNot(updatedUser.getUsername(), id)){
            return ResponseEntity.badRequest().body(username_exists);
        }

        if (userRepository.existsByEmailAndIdNot(updatedUser.getEmail(), id)){
            return ResponseEntity.badRequest().body(email_exists);
        }

        if (!existingUser.getUsername().equals(updatedUser.getUsername())){
            existingUser.setTimes_user_changes(existingUser.getTimes_user_changes() + 1);
        }

        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPassword(updatedUser.getPassword());

        userRepository.save(existingUser);
        return ResponseEntity.ok("User has been updated successfully!");
    }

    @GetMapping
    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id){
        return userRepository.findById(id).orElse(null);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUserById(@PathVariable Long id){
        if  (userRepository.existsById(id)){
            userRepository.deleteById(id);
            return ResponseEntity.ok("User has been deleted successfully!");
        } else{
            return ResponseEntity.badRequest().body("User does not exist.");
        }
    }

    @DeleteMapping("/masswipe")
    public ResponseEntity<String> deleteAllUsers(){
        try{
            userRepository.deleteAll();
            return ResponseEntity.ok("All users have been deleted successfully!");
        } catch (Exception e) {
            return  ResponseEntity.badRequest().body("Failed to delete all users!");
        }
    }

    @PutMapping("/{id}/isAdmin")
    public ResponseEntity<String> isAdmin(@PathVariable Long id){
        User adminUser =  userRepository.findById(id).orElse(null);
        if (adminUser == null){
            return ResponseEntity.badRequest().body("User does not exist.");
        }
        if (adminUser.isIs_admin()){
            return ResponseEntity.ok("User is already an admin.");
        }

        adminUser.setIs_admin(true);
        userRepository.save(adminUser);
        return ResponseEntity.ok("User has been changed to admin.");
    }

}
