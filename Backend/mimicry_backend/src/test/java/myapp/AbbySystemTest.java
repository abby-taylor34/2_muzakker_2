package myapp;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;

import static io.restassured.RestAssured.*;
import static io.restassured.matcher.RestAssuredMatchers.*;
import static org.hamcrest.Matchers.*;

public class AbbySystemTest {
    @BeforeEach
    public void setUp(){
        RestAssured.baseURI = "https://localhost:";
        RestAssured.port = 8080;
    }
    /*
    Test 1: Successfully create a User and check the information attached
    to the User. Check their email, username, password, etc.
    */
    //create the user via JSON request
    /*
    @Test
    public void whenRequestedPost_thenCreated() {
        with().body(new User(info)).when().request("POST", "/users").then().statusCode(201);
    }
     */
    //make sure that the given URL has a correct response and then assert the username is correct
    /*
    @Test
    public void givenUrl_whenSuccessOnGetsResponseAndJsonHasRequiredUsername_thenCorrect() {
        get("/user?username (or some id) = "__").then().statusCode(200).assertThat().username("__", equalTo("__"));
    }
     */
    //now that the user has been verified, perhaps we check each of the member variables
    /*
    @Test
    public void validateEmail(){
        get("/user/id=__").then().assertThat().body("user.email", equalTo(email));
    }
    @Test
    public void validatePassword() {
        get("/user/id=__").then.assertThat().body("user.password", equalTo(password));
    }
     */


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
