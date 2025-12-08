package myapp;

import com.mimicry.Friendship.Friendship;
import com.mimicry.Friendship.FriendshipRepository;
import com.mimicry.Game.GameRepository;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesManager;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.LobbyToGame.LobbyToGameService;
import com.mimicry.MimicryMain;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.User.UserType;
import io.restassured.RestAssured;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @Author: Abby Taylor
 * @Date: 12/04/2025
 *
 * For this testing file, we go through three types of tests: Users, Profile, and Friendships.
 * Each test either validates that a certain POST, GET, PUT, or DELETE method works for a certain controller
 * or validates that certain getters and setters return and evaluate the correct information.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = MimicryMain.class)
public class AbbySystemTest {
    /*
    Derive the local server port which can be assigned via the systems preferences.
    This makes sure we connect to the port the system needs to run properly.
     */
    @LocalServerPort
    private int port;
    /*
    A UserRepository object for getting and validating certain User object
    information for User test cases.
     */
    @Autowired
    UserRepository userRepository;
    /*
    A ProfileRepository object for getting and validating certain Profile object
    information for Profile test cases.
     */
    @Autowired
    LobbiesRepository lobbiesRepository;

    @Autowired
    GameRepository gameRepository;

    @Autowired
    LobbiesManager lobbiesManager;

    @Autowired
    LobbyToGameService lobbyToGameService;

    @Autowired
    LobbyParticipantsRepository lobbyParticipantsRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    /**
     * Before each test, we make sure the proper setup is involved on the localhost server.
     * Since we are using a random port that the system ensures, I make sure to log the port
     * number as a good way to tell it is properly connected in the test logs.
     */
    @Autowired
    FriendshipRepository friendshipRepository;

    @BeforeEach
    void setUpAndClearUsers() {
        // Configure RestAssured
        baseURI = "http://localhost";
        RestAssured.port = port;
        System.out.println("Running test on port: " + port);

        // Cleanup abby_test3
        userRepository.findByUsername("abby_test3").ifPresent(user -> {
            try {
                // Delete all friendships involving this user
                List<Friendship> friendships = friendshipRepository.findByUserId(user.getId());
                friendshipRepository.deleteAll(friendships);

                // Now delete the user
                delete("/user/{id}", user.getId())
                        .then().log().ifError()
                        .statusCode(anyOf(is(200), is(204), is(404)));
            } catch (Exception e) {
                System.out.println("Could not delete abby_test3: " + e.getMessage());
            }
        });

        // Cleanup update_abby_test3
        userRepository.findByUsername("update_abby_test3").ifPresent(user -> {
            try {
                // Delete all friendships involving this user
                List<Friendship> friendships = friendshipRepository.findByUserId(user.getId());
                friendshipRepository.deleteAll(friendships);

                // Now delete the user
                delete("/user/{id}", user.getId())
                        .then().log().ifError()
                        .statusCode(anyOf(is(200), is(204), is(404)));
            } catch (Exception e) {
                System.out.println("Could not delete update_abby_test3: " + e.getMessage());
            }
        });

        // Cleanup lobbies
        userRepository.findByUsername("abby_lobbies_test1").ifPresent(user -> {
            try {
                delete("/lobbies/owner/{ownerId}", user.getId())
                        .then().log().ifError();
            } catch (Exception e) {
                System.out.println("Could not delete lobbies for abby_lobbies_test1: " + e.getMessage());
            }
        });
    }




    //==============
    // USER TESTS
    //==============
    /**
     * Test 1: Successfully POST a User with the proper information.
     * If the request sends back a 201 or 400, 201 meaning that the User didn't exist
     * and is not created, and 400 tracks if the User already exists; then validate
     * that the POST method worked.
     */
    @Test
    @Order(1)
    public void userTesting() {
        /*
        Create the JSON string object to pass into the POST method.
        This one is a dummy test object for abby_test3, but can
        be changed to anything/anyone someone wants to test.
         */
        String json = """
                {
                    "username": "abby_test3",
                    "email": "abbytest3@email.com",
                    "password": "123"
                }
                """;

        /*
        Given the proper JSON string, we request to POST it to "/user"
        which is the basic URL for creating a new User object.
        Then from there, log if there is an error or otherwise validate
        that status code 201 or 400 came back.
        If the code is 400, make sure the log says "Username already exists!" since
        we do not delete certain Users between tests, it perhaps will say that.
         */
        given().contentType("application/json").body(json)
                .when().post("/user")
                .then().log().ifError().statusCode(anyOf(is(201), is(400)));

        User user = userRepository.findByUsername("abby_test3").get();
        //make sure the getUsername() works
        assertEquals("abby_test3", user.getUsername());
        //make sure the getPassword() works
        assertEquals("123", user.getPassword());

        /*
        Make sure the GET method for a user by id works.
         */
        get("/user/{id}", user.getId()).then().log().ifError().statusCode(200).body("id", is(user.getId().intValue()));

        /*
        Run a GET method on "/user/byUser/{username}" which should return the
        full User object for the User specified via the username.
        Then make sure the body "email" is equal to the correct email you are
        searching for.
        We also validate that the method returns the correct status code.
         */
        get("/user/byUser/abby_test3").then().statusCode(200).body("email", equalTo("abbytest3@email.com"));

        String updatedJson = """
                {
                    "username": "update_abby_test3",
                    "email": "update_abbytest3@email.com",
                    "password": "321"
                }
                """;

        Long id = user.getId();

        given().contentType("application/json").body(updatedJson)
                .when().put("/user/{id}", id)
                .then().log().ifError().statusCode(anyOf(is(200), is(400)));


        User updated = userRepository.findById(id).get();
        assertEquals("update_abby_test3", updated.getUsername());
        assertEquals(1, updated.getTimes_user_changes());
    }
    /**
     * Test 2: Validate that the email attached to the User is valid and exists
     * properly within the body given in Test 1.
     * Any information derived from a User object is a GET method, so we validate
     * that the GET method returns the correct body information for email.
     */
//    @Test
//    @Order(2)
//    public void validateUser(){
//        /**
//         * TODO: validate just about everything having to do with
//         * a User object instead of just the email!
//         */
//
//        User user = userRepository.findByUsername("abby_test3").get();
//        //make sure the getUsername() works
//        assertEquals("abby_test3", user.getUsername());
//        //make sure the getPassword() works
//        assertEquals("123", user.getPassword());
//
//        /*
//        Make sure the GET method for a user by id works.
//         */
//        get("/user/{id}", user.getId()).then().log().ifError().statusCode(200).body("id", is(user.getId().intValue()));
//
//        /*
//        Run a GET method on "/user/byUser/{username}" which should return the
//        full User object for the User specified via the username.
//        Then make sure the body "email" is equal to the correct email you are
//        searching for.
//        We also validate that the method returns the correct status code.
//         */
//        get("/user/byUser/abby_test3").then().statusCode(200).body("email", equalTo("abbytest3@email.com"));
//
//        String updatedJson = """
//                {
//                    "username": "update_abby_test3",
//                    "email": "update_abbytest3@email.com",
//                    "password": "321"
//                }
//                """;
//
//        Long id = user.getId();
//
//        given().contentType("application/json").body(updatedJson)
//                .when().put("/user/{id}", id)
//                .then().log().ifError().statusCode(anyOf(is(200), is(400)));
//
//
//        User updated = userRepository.findById(id).get();
//        assertEquals("update_abby_test3", updated.getUsername());
//        assertEquals(1, updated.getTimes_user_changes());
//
//    }


    //=================
    // PROFILE TESTS
    //=================
    /**
     * TODO: delete once Anna is done with it (if she uses it)
     */
    /**
     * Test 3: Access the existing User's Profile object from Test 1 and 2.
     * Validate that the GET method works for fetching a Profile object and validate
     * the basic information given to a new User is existing.
     */
//    @Test
//    @Order(3)
//    public void findAndValidateProfile(){
//        /*
//        Find the proper information needed for the User object such as
//        Id and convert it to an exact Int for parsing purposes.
//         */
//        User user = userRepository.findByUsername("abby_test3").get();
//        Long playerId = user.getId();
//        Long viewerId = playerId;
//        int expectedId = Math.toIntExact(playerId);
//
//        /*
//        The GET method is as follows: "/profiles/player/{playerId}?viewerId
//        We get the proper RequestedParam and input it into the URL link to
//        trigger a GET request for the User's profile as it is viewing itself.
//        We then validate that the status code is 200 and also that the Profile
//        player_id matches the User's Id.
//         */
//        given().queryParam("viewerId", viewerId)
//                        .when()
//                                .get("/profiles/player/{playerId}", playerId).then().statusCode(200).body("profile.id", equalTo(expectedId));
//
//        /*
//        Now find the Profile object associated with the player and run
//        some basic tests on it to make sure the Getters and Setters
//        are working properly.
//         */
//        Profile profile = profileRepository.findById(playerId).get();
//        //Set the profile status to ONLINE and make sure it shows correctly
//        profile.setStatus("ONLINE");
//        assertEquals("ONLINE", profile.getStatus());
//        //Find the totalGamesWon integer and make sure it is zero (which is default)
//        int totalGamesWon = profile.getTotalGamesWon();
//        assertEquals(0, totalGamesWon);
//        //Find the totalKills integer and make sure it is zero (which is default)
//        int totalKills = profile.getTotalKills();
//        assertEquals(0, totalKills);
//        //Find the isAdmin boolean and make sure it is false (which is default)
//        boolean isAdmin = profile.isAdmin();
//        assertFalse(isAdmin);
//        //Set the profile status to OFFLINE and make sure it shows correctly
//        profile.setStatus("OFFLINE");
//        assertEquals("OFFLINE", profile.getStatus());
//    }


    //=================
    // FRIENDS TESTS
    //=================
    /**
     * TODO: delete after Anna is done with it (if she wants it)
     */
    /**
     * Test 4: Take the User made from Test 1 and 2 and friend it with another dummy test User.
     * Valid the POST method works for the requesting Friendship and then validate
     * that the pending request exists between the Users.
     */
//    @Test
//    @Order(4)
//    public void validateFriendships(){
//        /*
//        Find the User object for abby_test1. The id for this User should be 98
//         */
//        User abby1 = userRepository.findByUsername("abby_test1").get();
//        /*
//        Find the User object for abby_test3. The id for this User should be 100
//         */
//        User abby3 = userRepository.findByUsername("abby_test3").get();
//        /*
//        Get the proper ids for the two Users
//         */
//        long requesterId = abby1.getId();
//        long receiverId = abby3.getId();
//
//        /*
//        Validate that the POST method works with status 200 (for created friendship)
//        or status 409 (for if the pending request already exists). Any error
//        will be logged.
//         */
//        given().when().post("/friendship/{requesterId}/request/{receiverId}", requesterId, receiverId).then().log().ifError().statusCode(anyOf(is(200), is(409)));
//        /*
//        Now find the Friendship between the two Users as a PENDING status.
//        Make sure the list is NOT EMPTY, which validates that the pending request
//        exists between the two Users.
//         */
//        List<Friendship> f1 = friendshipRepository.findPendingBetween(abby1, abby3);
//        assertFalse(f1.isEmpty());
//    }
//    /**
//     * Test 5: Take the Friendship made in Test 4 and accept the Friendship.
//     * Valid the POST method works for accepting Friendships and also validate
//     * that there is an existing accepted Friendship between the Users.
//     */
//    @Test
//    @Order(5)
//    public void validateFriendshipAcceptance(){
//        /*
//        Find the User object for abby_test1. The id for this User should be 98
//         */
//        User abby1 = userRepository.findByUsername("abby_test1").get();
//        /*
//        Find the User object for abby_test3. The id for this User should be 100
//         */
//        User abby3 = userRepository.findByUsername("abby_test3").get();
//        /*
//        Get the proper ids for the two Users
//         */
//        long requesterId = abby1.getId();
//        long receiverId = abby3.getId();
//
//        /*
//        Validate that the POST request works for accepting a Friendship, which should
//        return a 200 code (for a newly accepted Friendship), or a 409 code (they already exist
//        as an accepted FRIENDSHIP. It will also log for any errors.
//         */
//        given().when().post("/friendship/{requesterId}/accept/{receiverId}", requesterId, receiverId).then().log().ifError().statusCode(anyOf(is(200), is(409)));
//
//        /*
//        Validate that the Friendship object between the two Users is labeled as
//        ACCEPTED.
//        Then make sure the list is NOT EMPTY since it should exist.
//         */
//        List<Friendship> f2 = friendshipRepository.findAcceptedBetween(abby1, abby3);
//        assertFalse(f2.isEmpty());
//    }
//    /**
//     * Test 6: Take the Friendship accepted in Test 5 and delete it, therefore "unfriending"
//     * them.
//     * Validate that the DELETE method works and that the status of the Friendship between
//     * the User's is NONE as it does not exist anymore.
//     */
//    @Test
//    @Order(6)
//    public void validateFriendShipDelete(){
//        /*
//        Find the User object for abby_test1. The id for this User should be 98
//         */
//        User abby1 = userRepository.findByUsername("abby_test1").get();
//        /*
//        Find the User object for abby_test3. The id for this User should be 100
//         */
//        User abby3 = userRepository.findByUsername("abby_test3").get();
//        /*
//        Get the proper ids for the two Users
//         */
//        long requesterId = abby1.getId();
//        long receiverId = abby3.getId();
//
//        /*
//        Valid that the DELETE method works with unfriending two Users.
//        The method should return a 200 status code.
//         */
//        given().when().delete("/friendship/{user1Id}/unfriend/{user2Id}", requesterId, receiverId).then().log().ifError().statusCode(anyOf(is(200)));
//
//        /*
//        Validate that the GET method for retrieving a Friendship status
//        between the two Users works.
//        The method should return the body "NONE" and nothing else.
//         */
//        given().when().get("/friendship/{user1Id}/status/{userId2}", requesterId, receiverId).then().log().ifError().body(equalTo("NONE"));
//    }

    /**
     * TODO: Lobbies Testing
     *
     * Ideas are as follows:
     * - Create a new Public lobby and bring people in and out, validating
     * stress testing as well as proper handling
     * - Create a new Private lobby and bring people in and out, stress testing
     * as well as proper handling
     *
     * TODO: make the tests specific to Lobbies in WebSocket too!
     */

    /*
    abby_lobbies_test1
    Id: 1211

    abby_lobbies_test2
    Id: 1212

    abby_lobbies_test3
    Id: 1213

    abby_lobbies_test4
    Id: 1214

    abby_lobbies_test5
    Id: 1215
     */

    @Test
    public void lobbiesTesting() throws InterruptedException {
        int lobbyCode = given()
                .queryParam("ownerId", 1211)
                .queryParam("name", "PublicTest")
                .when()
                .post("/lobbies/public")
                .then()
                .statusCode(201)
                .body("ownerId", equalTo(1211))
                .body("name", equalTo("PublicTest"))
                .extract()
                .path("lobbyCode");


        Thread.sleep(1000);

        Long ownerId = 1211L;
        Long abbytest2Id = 1212L;

        // Join the lobby
        lobbiesManager.joinLobby(lobbyCode, abbytest2Id);

        // Fetch updated lobby
        Lobbies updated = lobbiesRepository.findByOwnerId(ownerId).get();

        // Verify lobby code
        assertEquals(lobbyCode, updated.getLobbyCode());

        // Check if participants exist in THIS lobby (not if lobbies exist with those IDs)
        boolean abby1InLobby = lobbyParticipantsRepository
                .existsByLobbyLobbyCodeAndUserId(updated.getLobbyCode(), ownerId);
        boolean abby2InLobby = lobbyParticipantsRepository
                .existsByLobbyLobbyCodeAndUserId(updated.getLobbyCode(), abbytest2Id);

        System.out.println("Owner (1211) in lobby: " + abby1InLobby);
        System.out.println("Player 2 (1212) in lobby: " + abby2InLobby);

        assertTrue(abby1InLobby, "Owner should be in the lobby");
        assertTrue(abby2InLobby, "Second player should be in the lobby");

    }


    /**
     * TODO: Maps Testing
     *
     * This is currently on hold until we know if/what we are doing with
     * Maps in the WebSocket.
     *
     * Ideally tests would be fetching the proper information, the proper communication
     * and then loading maps with logs.
     */

    /**
     * TODO: Notifications Testing
     *
     * Ideas are as follows:
     * - Create a new Notification between two Users that is set up as
     * a Friendship of some sort, or just a general message. Make sure the
     * type, message, from, and to usernames are correct.
     * - Use the User made in the UserTesting that is an admin and attempt
     * to send a broadcast message. Use another User that is NOT an admin
     * and try and send a broadcast message.
     * - PastNotifications and clearing notifications testing such as single clear
     * and UserNotifications all clear.
     *
     * For these, there might need to be an implementation of a dummy controller
     * or more logging stuff such as printing to the console so we know
     * what is happening when. More to come on that.
     */
}
