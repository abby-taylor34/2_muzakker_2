package muzakker.user_table_implementation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UsersController {
    @Autowired
    private UsersRepository usersRepository;

    //set up the print Strings for the username exists and email exists error checks
    private final String username_exists = "Username already exists!";
    private final String email_exists = "Email already exists!";

    //function for adding a user and their information (such as a login) (POST)
    // /users
    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody Users user) {
        if (usersRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body(username_exists);
        }

        if (usersRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body(email_exists);
        }

        try{
            Users newUser = usersRepository.save(user);
            return ResponseEntity.ok("User has been successfully created! ID: " + newUser.getUser_id());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create user: " + e.getMessage());
        }
    }

        //function for changing user information by id (PUT)
        // /users/id
        @PutMapping("/{id}")
        public ResponseEntity<String> updateUser (@PathVariable Long id, @RequestBody Users updatedUser){
            Users existingUser = usersRepository.findById(id).orElse(null);
            if (existingUser == null) {
                return ResponseEntity.badRequest().body("User does not exist.");
            }

            // Check for duplicate username/email among other users
            if (usersRepository.existsByUsernameAndIdNot(updatedUser.getUsername(), id)) {
                return ResponseEntity.badRequest().body(username_exists);
            }

            if (usersRepository.existsByEmailAndIdNot(updatedUser.getEmail(), id)) {
                return ResponseEntity.badRequest().body(email_exists);
            }

            // Update fields
            existingUser.setUsername(updatedUser.getUsername());
            existingUser.setEmail(updatedUser.getEmail());
            existingUser.setUser_password(updatedUser.getUser_password());

            usersRepository.save(existingUser);
            return ResponseEntity.ok("User has been successfully updated!");
        }

        //function for getting user information for complete list (GET)
        // /users
        @GetMapping
        public List<Users> getAllUsers () {
            return usersRepository.findAll();
        }

        //function for getting user information by id (GET)
        // /users/id
        @GetMapping("/{id}")
        public Users getUserById (@PathVariable Long id){
            return usersRepository.findById(id).orElse(null);
        }

        //function for deleting user information by id (DELETE)
        // /users/id
        @DeleteMapping("/{id}")
        public ResponseEntity<String> deleteUser (@PathVariable Long id){
            if (usersRepository.existsById(id)) {
                usersRepository.deleteById(id);
                return ResponseEntity.ok("User deleted successfully!");
            } else {
                return ResponseEntity.notFound().build();
            }
        }

        // DELETE /users/masswipe → delete all users
        @DeleteMapping("/masswipe")
        public ResponseEntity<String> deleteAllUsers () {
            try {
                usersRepository.deleteAll();
                return ResponseEntity.ok("All users deleted successfully!");
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body("Failed to delete all users.");
            }
        }
}
