package __muzakker_2.user_table_implementation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UsersController {
    @Autowired
    private UsersRespository usersRespository;

    //set up the print Strings for the success and failure of adding aspects
    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    //function for adding a user and their information (such as a login) (POST)
    // /users/login

    //function for changing user information by id (PUT)
    // /users/id

    //function for deleting user information by id (DELETE)
    // /users/id

    //function for getting user information for complete list (GET)
    // /users

    //function for getting user information by id (GET)
    // /users/id

    //function for complete wipe of whole table to reset it to empty besides the columns (DELETE)
    // /users/masswipe
}
