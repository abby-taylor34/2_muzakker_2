package myapp;

import com.mimicry.Friendship.Friendship;
import com.mimicry.Friendship.FriendshipRepository;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = com.mimicry.MimicryMain.class)
public class AbbySystemTest {

    @LocalServerPort
    private int port;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ProfileRepository profileRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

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
                    "username": "abby_test3",
                    "email": "abbytest3@email.com",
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
        get("/user/byUser/abby_test3").then().statusCode(200).body("email", equalTo("abbytest3@email.com"));
    }


    //=================
    // PROFILE TESTS
    //=================
    /*
    Test 3: Access the existing User's Profile object from Test 1 and 2.
    Validate that the GET method works for fetching a Profile object and validate
    the basic information given to a new User is existing.
    */
    @Test
    @Order(3)
    public void findAndValidateProfile(){
        User user = userRepository.findByUsername("abby_test3").get();
        Long playerId = user.getId();
        Long viewerId = playerId;

        int expectedId = Math.toIntExact(playerId);

        given().queryParam("viewerId", viewerId)
                        .when()
                                .get("/profiles/player/{playerId}", playerId).then().statusCode(200).body("profile.id", equalTo(expectedId));

        Profile profile = profileRepository.findById(playerId).get();

        profile.setStatus("ONLINE");
        assertEquals("ONLINE", profile.getStatus());

        int totalGamesWon = profile.getTotalGamesWon();
        assertEquals(0, totalGamesWon);

        int totalKills = profile.getTotalKills();
        assertEquals(0, totalKills);

        boolean isAdmin = profile.isAdmin();
        assertFalse(isAdmin);

        profile.setStatus("OFFLINE");
        assertEquals("OFFLINE", profile.getStatus());
    }

    //=================
    // FRIENDS TESTS
    //=================
    /*
    Test 4: Take the user made from Test 1 and 2 and friend it with another dummy test User.
    Validate the POST method works for the requesting Friendship and then
    validate that the pending request exists between the Users.
    */
    @Test
    @Order(4)
    public void validateFriendships(){
        //id = 98
        User abby1 = userRepository.findByUsername("abby_test1").get();
        //id = 99
        User abby3 = userRepository.findByUsername("abby_test3").get();

        long requesterId = abby1.getId();
        long receiverId = abby3.getId();

        /*
        Make sure that the friendship is given as pending.
         */
        given().when().post("/friendship/{requesterId}/request/{receiverId}", requesterId, receiverId).then().log().ifError().statusCode(anyOf(is(200), is(409)));

        List<Friendship> f1 = friendshipRepository.findPendingBetween(abby1, abby3);
        assertFalse(f1.isEmpty());
    }

    /*
    Test 5: Take the Friendship made in Test 4 and accept the Friendship.
    Validate the POST method works for accepting Friendships and also validate
    that there is an existing accepted Friendship between the Users.
     */
    @Test
    @Order(5)
    public void validateFriendshipAcceptance(){
        //id = 98
        User abby1 = userRepository.findByUsername("abby_test1").get();
        //id = 99
        User abby3 = userRepository.findByUsername("abby_test3").get();

        long requesterId = abby1.getId();
        long receiverId = abby3.getId();
        given().when().post("/friendship/{requesterId}/accept/{receiverId}", requesterId, receiverId).then().log().ifError().statusCode(anyOf(is(200), is(409)));

        List<Friendship> f2 = friendshipRepository.findAcceptedBetween(abby1, abby3);
        assertFalse(f2.isEmpty());
    }

    /*
    Test 6: Take the Friendship accepted in Test 5 and delete it, therefore "unfriending" them.
    Validate that the DELETE method works and that the status of the Friendship
    between User's is NONE as it does not exist anymore.
     */
    @Test
    @Order(6)
    public void validateFriendShipDelete(){
        //id = 98
        User abby1 = userRepository.findByUsername("abby_test1").get();
        //id = 100
        User abby3 = userRepository.findByUsername("abby_test3").get();

        long requesterId = abby1.getId();
        long receiverId = abby3.getId();
        given().when().delete("/friendship/{user1Id}/unfriend/{user2Id}", requesterId, receiverId).then().log().ifError().statusCode(anyOf(is(200)));

        given().when().get("/friendship/{user1Id}/status/{userId2}", requesterId, receiverId).then().log().ifError().body(equalTo("NONE"));
    }

}
