package myapp;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = com.mimicry.MimicryMain.class)
public class AbbySystemTest {

    @LocalServerPort
    private int port;

    @Autowired
    UserRepository userRepository;

    @BeforeEach
    void setUp(){
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        System.out.println("Running test on port: " + port);
    }

    //==============
    // USER TESTS
    //==============
    /*
    Test 1: Successfully POST a User with the proper information.
    If the request sends back a 201 or 400 code, 201 means the User didn't exist
    and it created it, and 400 tracks if the User already exists.
    */
    @Test
    @Order(1)
    public void whenRequestedPost_thenCreated() {
        String json = """
                {
                    "username": "abby_test2",
                    "email": "abbytest2@email.com",
                    "password": "123"
                }
                """;

        given().contentType("application/json").body(json)
                .when().post("/user")
                .then().log().ifError().statusCode(anyOf(is(201), is(400)));
    }
    /*
    Test 2: Validate that the email attached to the user is valid and exists
    properly within the body given in Test 1.
     */
    @Test
    @Order(2)
    public void validateEmail(){
        get("/user/byUser/abby_test2").then().statusCode(200).body("username", equalTo("abby_test2"));
    }
    /*
    Test 3: Valid that the password attached to the user if valid
    and exists properly within the body given in Test 1.
     */
    @Test
    @Order(3)
    public void validatePassword() {
        User user = userRepository.findByUsername("abby_test2").get();
        assertEquals("123", user.getPassword());
    }


    //=================
    // PROFILE TESTS
    //=================
    /*
    Test 2: Create a User and access their Profile, making sure all information
    is zero or blank to start. Then modify their Profile and make sure it modifies correctly
    in terms of kills, time played, stuff like that.
    */


    /*
    Test 3: Make a second User to connect to the User from Test 2 via Friendship. Make
    sure the request went through with the correct state, then accept the friendship
    that will show the correct state after too. Perhaps can make the User from Test 1 try and
    friend Test 3, but Test 3 rejects them too to show the backwards process.
    */


    /*
    Test 4: Send a Notification to a User and make sure it properly displays and clears.
    */

}
