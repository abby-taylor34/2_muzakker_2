package __muzakker_2.user_table_implementation;

import org.springframework.beans.factory.annotation.Autowired;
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

    //function for adding a user and their information (such as a login)

    //function for changing user information

    //function for deleting user information
}
