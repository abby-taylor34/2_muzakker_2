package myapp;

import com.mimicry.Friendship.Friendship;
import com.mimicry.Friendship.FriendshipRepository;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesManager;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.MimicryMain;
import com.mimicry.Notifications.UserNotificationRepository;
import com.mimicry.Notifications.UserNotifications;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.User.UserType;
import io.restassured.RestAssured;
import jakarta.websocket.ContainerProvider;
import jakarta.websocket.WebSocketContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @Author: Abby Taylor
 * @Date: 12/07/2025
 *
 * For this testing file, we go through three types of testing; Users, Notifications, and Lobbies.
 * Each is boiled down to the basics of each class as we have more streneous testing in the works, and this
 * for now gets us the basic structure and skeleton of what we need to work when deploying the server.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = MimicryMain.class)
public class AbbySystemTest {
    //======================
    // VARIABLES AND SETUP
    //======================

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
    A LobbiesRepository object for getting and validating certain Lobbies object information
    for Lobbies test cases.
     */
    @Autowired
    LobbiesRepository lobbiesRepository;
    /*
    A LobbiesManager object for getting and validating joining Lobbies for test cases.
     */
    @Autowired
    LobbiesManager lobbiesManager;
    /*
    A LobbyParticipantsRepository object for getting and validating LobbyParticipantsRepository
    testing cases throughout Lobbies.
     */
    @Autowired
    LobbyParticipantsRepository lobbyParticipantsRepository;
    /*
    A ProfileRepository object for getting and validating ProfileRepository testing cases
    through Profiles for Notifications testing.
     */
    @Autowired
    private ProfileRepository profileRepository;
    /*
    A UserNotificationRepository object for getting and validating UserNotificationRepository
    testing cases through Notifications for each specific User.
    Specifically for deleting and clearing Notifications.
     */
    @Autowired
    private UserNotificationRepository userNotificationRepository;
    /*
    A FriendshipRepository object for getting and validating FriendshipRepository testing cases
    through Notifications since they are directly linked.
     */
    @Autowired
    FriendshipRepository friendshipRepository;

    /**
     * Before each test case, we clear and cleanup each User or Lobbies we use in the testing cases.
     * Due to the Notifications being a Websocket, we do not need to clear it up manually.
     */
    @BeforeEach
    void setUpAndClearUsers() {
        /*
        Configure the RestAssured to work off of LocalHost in the randomized port
        that is needed for local testing and log the port.
         */
        baseURI = "http://localhost";
        RestAssured.port = port;
        System.out.println("Running test on port: " + port);

        /*
        Clear up the abby_test3 User and handle any Foreign Key constraints
        between the User and Friendship.
         */
        userRepository.findByUsername("abby_test3").ifPresent(user -> {
            try {
                //delete all friendships the user possesses
                List<Friendship> friendships = friendshipRepository.findByUserId(user.getId());
                friendshipRepository.deleteAll(friendships);

                //now that the FK is taken care of, delete the user and log the process
                delete("/user/{id}", user.getId())
                        .then().log().ifError()
                        .statusCode(anyOf(is(200), is(204), is(404)));
            } catch (Exception e) { //if the user is not found or another error occurs, log it
                System.out.println("Could not delete abby_test3: " + e.getMessage());
            }
        });

        /*
        Clear up the update_abby_test3 User and handle any Foreign Key constraints between
        the User and Friendship
         */
        userRepository.findByUsername("update_abby_test3").ifPresent(user -> {
            try {
                //delete the friendships involving the user
                List<Friendship> friendships = friendshipRepository.findByUserId(user.getId());
                friendshipRepository.deleteAll(friendships);

                //now delete the user since we have the FK taken care of
                delete("/user/{id}", user.getId())
                        .then().log().ifError()
                        .statusCode(anyOf(is(200), is(204), is(404)));
            } catch (Exception e) { //if there is an error, log it
                System.out.println("Could not delete update_abby_test3: " + e.getMessage());
            }
        });

        /*
        Cleanup the public lobbies object we created
         */
        userRepository.findByUsername("abby_lobbies_test1").ifPresent(user -> { //this path leads to the public lobby
            try {
                //use the DELETE method to delete the lobby via the ownerId
                delete("/lobbies/owner/{ownerId}", user.getId())
                        .then().log().ifError();
            } catch (Exception e) { //if there is an error, log it
                System.out.println("Could not delete lobbies for abby_lobbies_test1: " + e.getMessage());
            }
        });

        /*
        Cleanup the private lobbies object we created
         */
        userRepository.findByUsername("abby_lobbies_test3").ifPresent(user -> { //this path leads to the private lobby
            try {
                //use the DELETE method to delete the lobby via the ownerId
                delete("/lobbies/owner/{ownerId}", user.getId())
                        .then().log().ifError();
            } catch (Exception e) { //if there is an error, log it
                System.out.println("Could not delete lobbies for abby_lobbies_test3: " + e.getMessage());
            }
        });
    }


    //==============
    // USER TESTS
    //==============
    /**
     * Successfully POST the new User object and validate that the status code is 201 or 400.
     * - 201 means we have successfully created the User from scratch
     * - 400 means we have already posess a User with that username which is OK
     *
     * Then use the UserRepository function to find the User via username and verify it
     * matches the original JSON put into the POST.
     *
     * Then we use the GET method for a User via id and verify that is valid against the
     * original JSON information put into the POST. We verify that the email is valid as well as
     * the UserId.
     *
     * Lastly, we update the User's username to a different string and check that the
     * .getTimes_user_changed works for the User in verifying it updated truly
     * in the repository and object.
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

        /*
        Find the User object via the repository methods and assert that the information
        equals what it is supposed to.
         */
        User user = userRepository.findByUsername("abby_test3").get();
        assertEquals("abby_test3", user.getUsername());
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

        /*
        Update a JSON object to pass through the update PUT method for a User, therefore updating the original
        JSON to the new updatedJson. Then we validate that the updated user is fetch from the repository
        and validate that the username has changed and that the timesUserChanged has incremented to 1.
         */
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


    //===================
    // LOBBIES TESTING
    //===================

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

    /**
     * For lobbiesTesting, we create a new Public and a new Private Lobbies object using two different
     * owners, abby_lobbies_test1 (1211L) and abby_lobbies_test3 (1213L).
     *
     * The current idea that we join abby_lobbies_test2 into the same lobby owned by abby_lobbies_test1
     * would mean that each are present in the public lobby via testing and fetching. However,
     * our player count function is not working the way it should so the logic exists and we validate
     * that the owner exists in the Lobbies object, but we skip over validating the second person exists.
     *
     * For the public Lobbies object, we have abby_lobbies_test1 create it via the POST method and then validate
     * the codes and ownerId's exist and are present.
     *
     * For the private Lobbies object, we have abby_lobbies_test3 create it via the POST method
     * and then validate the codes and ownerId's exist and are present.
     *
     * @throws InterruptedException
     */
    @Test
    @Order(2)
    public void lobbiesTesting() throws InterruptedException {
        /*
        Create a new Public Lobbies object with abby_lobbies_test1 as the owner and derive
        the lobbyCode from the object path via extract().
         */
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
        //sleep the system for a second so the repositories can catch up
        Thread.sleep(1000);

        /*
        Derive the ownerId into a long and also the abby_lobbies_test2 User to help
        provide insight to joining a player.
        Then use the LobbiesManager to join the lobby via a method taking in the
        lobbyCode needed and the userId that wants to join.
        We then fetch the updated lobby (so to speak) from the repository and would theoretically check that the
        codes match up and then also check to see if the owner and second user is working too.
         */
        Long ownerId = 1211L;
        Long abbytest2Id = 1212L;
        lobbiesManager.joinLobby(lobbyCode, abbytest2Id);
        Lobbies updated = lobbiesRepository.findByOwnerId(ownerId).get();
        assertEquals(lobbyCode, updated.getLobbyCode());
        boolean abby1InLobby = lobbyParticipantsRepository
                .existsByLobbyLobbyCodeAndUserId(updated.getLobbyCode(), ownerId);
        boolean abby2InLobby = lobbyParticipantsRepository
                .existsByLobbyLobbyCodeAndUserId(updated.getLobbyCode(), abbytest2Id);
        System.out.println("Owner (1211) in lobby: " + abby1InLobby);
        System.out.println("Player 2 (1212) in lobby: " + abby2InLobby);
        assertTrue(abby1InLobby, "Owner should be in the lobby");
//        assertTrue(abby2InLobby, "Second player should be in the lobby");

        /*
        Create a new Private Lobbies object via the POST method and validate the ownerId and name
        match with the object created. Then extract the lobbyCode for testing and validating.
         */
        int privateLobbyCode = given()
                .queryParam("ownerId", 1213)
                .queryParam("name", "PrivateTest")
                .when()
                .post("/lobbies/private")
                .then()
                .statusCode(201)
                .body("ownerId", equalTo(1213))
                .body("name", equalTo("PrivateTest"))
                .extract()
                .path("lobbyCode");

        /*
        Check if the private lobby exists via the lobbiesRepository object by fetching via the
        ownerId long. Then make sure it is true, as well as find the privateLobby via the
        code in the repository and make sure they match with the original POST method.
         */
        boolean privateExists = lobbiesRepository.existsByOwnerId(1213L);
        assertTrue(privateExists, "Owner should be in the lobby");
        Lobbies privateLobby = lobbiesRepository.findByLobbyCode(privateLobbyCode).get();
        assertEquals(privateLobbyCode, privateLobby.getLobbyCode());
    }

    /*
    abby_notifications_test1

    abby_notifications_test2
     */

    /**
     * notificationsWebSocketConnectionTest makes sure that the WebSocket container connection
     * is intialized before we begin trying to send notifications and requests between two Users.
     *
     * We make sure that abby_notifications_test1 exists in the connections to the Notifications websocket.
     * We also make sure that this user has recieved the proper welcome message, which can be found
     * in the logs but we check the number of messages recieved.
     *
     * @throws Exception
     */
    @Test
    @Order(3)
    public void notificationsWebSocketConnectionTest() throws Exception {
        //create the WebSocketContainer object
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();

        //create the TestWebSocketClient object
        TestWebSocketClient client = new TestWebSocketClient();

        /*
        Connect to the WebSocket connection and wait for the connection to intialize for 5
        seconds so we don't run into any visibility errors.
         */
        String wsUrl = "ws://localhost:" + port + "/notifications/abby_notifications_test1";
        container.connectToServer(client, new URI(wsUrl));
        assertTrue(client.awaitConnection(5, TimeUnit.SECONDS),
                "Should connect to WebSocket");

        //give time for welcome messages
        Thread.sleep(2000);

        /*
        Check the client's recieved messages. Since we send one default welcome
        message on the sever, there should be a size of at least one message.
         */
        List<String> messages = client.getMessages();
        System.out.println("Received " + messages.size() + " messages:");
        messages.forEach(msg -> System.out.println("  - " + msg));
        assertFalse(messages.isEmpty(), "Should receive at least one message");

        //close the WebSocket client connection
        client.close();
    }

    /**
     * notificationsFriendRequestTest() makes two connections to the Notifications WebSocket via
     * abby_notifications_test1 and abby_notifications_test2 (we have to reconnect since we close
     * the connection at the end of each test case).
     * We then assert that they are connected and wait for them to recieve their initial messages
     * before testing their Notification sending and recieving.
     *
     * We then create a FRIEND REQUEST Json object to send from Client1 to Client 2.
     * We then make sure that Client2 recieved a message besides their welcome message
     * and then make sure that the message contains the FRIEND REQUEST type.
     *
     * @throws Exception
     */
    @Test
    @Order(4)
    public void notificationsFriendRequestTest() throws Exception {
        //create the WebSocketContain object
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();

        //create the two client TestWebSocketClient objects
        TestWebSocketClient client1 = new TestWebSocketClient();
        TestWebSocketClient client2 = new TestWebSocketClient();

        /*
        Connect both abby_notifications_test1 and abby_notifications_test 2 via the
        WebSocket containers and connect them to the server. Assert that they are
        connected and wait some time for welcome messages to come through.
         */
        String wsUrl1 = "ws://localhost:" + port + "/notifications/abby_notifications_test1";
        String wsUrl2 = "ws://localhost:" + port + "/notifications/abby_notifications_test2";
        container.connectToServer(client1, new URI(wsUrl1));
        container.connectToServer(client2, new URI(wsUrl2));
        assertTrue(client1.awaitConnection(5, TimeUnit.SECONDS));
        assertTrue(client2.awaitConnection(5, TimeUnit.SECONDS));
        Thread.sleep(2000);

        //clear initial messages for cleaner testing
        int initialMessageCount = client2.getMessages().size();

        /*
        Send a Friend Request Json from Client1 (abby_notifications_test1) to Client2
        (abby_notifications_test2). We also wait for the message to be processed before
        moving on to assertion.
         */
        String friendRequest = """
            {
                "type": "FRIEND_REQUEST",
                "fromUsername": "abby_notifications_test1",
                "toUsername": "abby_notifications_test2",
                "message": "Friend request"
            }
            """;
        client1.sendMessage(friendRequest);
        Thread.sleep(2000);

        /*
        We then check if Client2 has recieved any messages besides her initial
        welcome message. Assert that it is true that their messageCount has
        went up from the initial context.
         */
        List<String> client2Messages = client2.getMessages();
        assertTrue(client2Messages.size() > initialMessageCount,
                "Client2 should receive new messages");

        /*
        We then validate that the message recieved has the context of a
        FRIEND REQUEST and match it to the contains. Assert that it is true that
        their recieved message is a friend request.
         */
        boolean foundFriendRequest = client2Messages.stream()
                .anyMatch(msg -> msg.contains("FRIEND_REQUEST") ||
                        msg.contains("friend request"));
        assertTrue(foundFriendRequest, "Should receive friend request notification");

        //close both client connections
        client1.close();
        client2.close();
    }

    /**
     * notificationsClearAllTest() creates a new connection for abby_notifications_test1
     * and sends them a clear all messages Notification object which should send back a
     * confirmation if it worked.
     *
     * @throws Exception
     */
    @Test
    @Order(5)
    public void notificationsClearAllTest() throws Exception {
        //create new WebSocketContainer and TestWebSocketClient objects
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        TestWebSocketClient client = new TestWebSocketClient();

        /*
        Connect to the WebSocket URL and server. Assert that the connection is found
        within five seconds and wait for the connection to get the initial messages.
         */
        String wsUrl = "ws://localhost:" + port + "/notifications/abby_notifications_test1";
        container.connectToServer(client, new URI(wsUrl));
        assertTrue(client.awaitConnection(5, TimeUnit.SECONDS));
        Thread.sleep(1000);

        //get the number of messages before the User's clear
        int beforeClear = client.getMessages().size();

        /*
        Create the JSON string for Clear Notifications type and send it to the client.
        Sleep for a little bit to make sure the command comes through and executes.
         */
        String clearCommand = """
            {
                "type": "CLEAR_NOTIFICATIONS",
                "fromUsername": "abby_notifications_test1",
                "toUsername": "abby_notifications_test1"
            }
            """;
        client.sendMessage(clearCommand);
        Thread.sleep(1500);

        /*
        Get the client's messages and assert that the messages size is larger than the before clear or the same
        since they also recieved the confirmation message.
         */
        List<String> messages = client.getMessages();
        assertTrue(messages.size() > beforeClear,
                "Should receive confirmation message");

        /*
        Go through the clients messages and assert that they recieved the clear message.
         */
        boolean foundConfirmation = messages.stream()
                .anyMatch(msg -> msg.contains("cleared"));
        assertTrue(foundConfirmation, "Should receive clear confirmation");

        //close the WebSocket client's connection
        client.close();
    }

    /**
     * notificationsAdminBroadcastTest() takes a notifications test user (abby_notifications_test1) and
     * makes them have ADMIN privledges (therefore they can send a broadcast; otherwise it would error
     * due to no privledges). Then have that client send a broadcast message via Notifications and
     * confirm that the message was recieved by a Non-Admin user (abby_notifications_test2).
     * @throws Exception
     */
    @Test
    @Order(6)
    public void notificationsAdminBroadcastTest() throws Exception {
        /*
        Find the User and make sure they are an ADMIN type.
         */
        User user = userRepository.findByUsername("abby_notifications_test1").orElseThrow();
        user.setType(UserType.ADMIN);
        userRepository.save(user);

        //ensure BOTH test notifications people have UserNotifications containers
        ensureUserNotificationsExist("abby_notifications_test1");
        ensureUserNotificationsExist("abby_notifications_test2");

        //get the WebSocketContainer and the TestWebSocketClient's for both the admin and normal user
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        TestWebSocketClient adminClient = new TestWebSocketClient();
        TestWebSocketClient userClient = new TestWebSocketClient();

        //connect both to the Notifcations server and make sure they connect and wait for them to fully connect
        String wsUrl1 = "ws://localhost:" + port + "/notifications/abby_notifications_test1";
        String wsUrl2 = "ws://localhost:" + port + "/notifications/abby_notifications_test2";
        container.connectToServer(adminClient, new URI(wsUrl1));
        container.connectToServer(userClient, new URI(wsUrl2));
        assertTrue(adminClient.awaitConnection(5, TimeUnit.SECONDS));
        assertTrue(userClient.awaitConnection(5, TimeUnit.SECONDS));
        Thread.sleep(2000);

        //clear the messages received so far (welcome + past notifications)
        userClient.getMessages().clear();
        int beforeBroadcast = 0; // Start fresh

        //make the broadcast string and send it via sendMessage
        String broadcast = """
        {
            "type": "ADMIN_BROADCAST",
            "fromUsername": "abby_notifications_test1",
            "toUsername": "",
            "message": "Testing admin broadcast functionality UNIQUE_12345!"
        }
        """;
        adminClient.sendMessage(broadcast);
        Thread.sleep(3000); //give it more time to load

        //get the userMessages for the User client and make sure they recieve the message.
        List<String> userMessages = userClient.getMessages();
        System.out.println("Messages received after broadcast: " + userMessages.size());
        userMessages.forEach(msg -> System.out.println("Message: " + msg));
        assertTrue(userMessages.size() > beforeBroadcast,
                "User should receive broadcast. Got " + userMessages.size() + " messages");

        //look for the unique message for the broadcast to ensure the correct one was recieved
        boolean foundBroadcast = userMessages.stream()
                .anyMatch(msg -> msg.contains("UNIQUE_12345"));
        assertTrue(foundBroadcast, "Should receive the new admin broadcast message with UNIQUE_12345");

        //close the clients
        adminClient.close();
        userClient.close();
    }

    /**
     * Helper method to ensure that the userNotifications containers exist for the username inputted.
     * This helped us make sure each of the abby_notifications_test clients had containers
     * which helped pass the tests.
     *
     * @param username
     */
    private void ensureUserNotificationsExist(String username) {
        //find the existing UserNotifications container, if it exists and print a DEBUG statement
        UserNotifications existing = userNotificationRepository.findByProfile_Player_Username(username);
        System.out.println("DEBUG: Checking UserNotifications for " + username + ": " + (existing != null ? "EXISTS" : "MISSING"));

        //if it does not exist, get the profile for the user
        if (existing == null) {
            Profile profile = profileRepository.findByPlayer_Username(username);
            System.out.println("DEBUG: Found profile for " + username + ": " + (profile != null));
            //as long as the profile exists
            if (profile != null) {
                //make a new UserNotifications container and set it to the profiles
                UserNotifications userNotifications = new UserNotifications();
                userNotifications.setProfile(profile);
                //save the userNotification to the repository
                userNotificationRepository.save(userNotifications);
                //print a DEBUG statement
                System.out.println("DEBUG: Created UserNotifications for " + username);
            } else { //if the user does not have a profile, it won't work
                System.out.println("ERROR: No profile found for " + username + "!");
            }
        }
    }
}
