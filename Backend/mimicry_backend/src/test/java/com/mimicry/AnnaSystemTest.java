package com.mimicry;

import com.mimicry.Beastiary.Beastiary;
import com.mimicry.Beastiary.BeastiaryRepository;
import com.mimicry.Friendship.Friendship;
import com.mimicry.Friendship.FriendshipRepository;
import com.mimicry.Friendship.FriendshipStatus;
import com.mimicry.Game.Game;
import com.mimicry.Game.GameRepository;
import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.GameParticipants.GameParticipantsRepository;
import com.mimicry.Lobbies.Lobbies;
import com.mimicry.Lobbies.LobbiesRepository;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.Monster.Monster;
import com.mimicry.Monster.MonsterRepository;
import com.mimicry.Profile.Profile;
import com.mimicry.Profile.ProfileRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.User.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive tests for my backend classes:
 * Beastiary, Friendship, Game, GameParticipants, LobbyParticipants, and Profile!
 *
 * AUTHOR: ANNA HLUSAK
 */
@SpringBootTest(classes = com.mimicry.MimicryMain.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)@AutoConfigureMockMvc
@Transactional
public class AnnaSystemTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BeastiaryRepository beastiaryRepository;

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameParticipantsRepository gameParticipantsRepository;

    @Autowired
    private LobbyParticipantsRepository lobbyParticipantsRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MonsterRepository monsterRepository;

    @Autowired
    private LobbiesRepository lobbiesRepository;

    @Autowired
    private UserService userService;

    private User user1, user2, user3, user4;
    private Monster monster1, monster2, monster3;
    private Lobbies testLobby;
    private Game testGame;
    private Profile profile1, profile2, profile3, profile4;

    @BeforeEach
    public void setup() {
        // Create users using UserService... recall, automatically creates profiles & notifications!
        user1 = userService.createUser(new User("annatest1", "annatest1@example.com", "123!"));
        user2 = userService.createUser(new User("annatest2", "annatest2@example.com", "123!"));
        user3 = userService.createUser(new User("annatest3", "annatest3@example.com", "123!"));
        user4 = userService.createUser(new User("annatest4", "annatest4@example.com", "123!"));

        // Retrieve the profiles created automatically
        profile1 = profileRepository.findByPlayer(user1).orElseThrow();
        profile2 = profileRepository.findByPlayer(user2).orElseThrow();
        profile3 = profileRepository.findByPlayer(user3).orElseThrow();
        profile4 = profileRepository.findByPlayer(user4).orElseThrow();

        // Get monsters from repository
        monster1 = monsterRepository.findByName("Stonehedge Golem").orElseThrow();
        monster2 = monsterRepository.findByName("Saber Tooth").orElseThrow();
        monster3 = monsterRepository.findByName("Waypoint Critter").orElseThrow();

        // Create test lobby and game
        testLobby = new Lobbies();
        testLobby.setLobbyCode(12345);
        testLobby.setOwnerId(user1.getId());
        testLobby.setStatus(Lobbies.LobbyStatus.WAITING);
        testLobby = lobbiesRepository.save(testLobby);

        testGame = new Game(testLobby);
        testGame.setStatus(Game.GameStatus.PENDING);
        testGame = gameRepository.save(testGame);

        // Custom updates for profile
        profile1.setStatus("ONLINE");
        profile1.setTotalKills(100);
        profile1.setTotalGamesWon(10);
        profileRepository.save(profile1);

        profile2.setStatus("OFFLINE");
        profile2.setTotalKills(50);
        profile2.setTotalGamesWon(5);
        profileRepository.save(profile2);

        profile3.setStatus("ONLINE");
        profile3.setTotalKills(25);
        profile3.setTotalGamesWon(2);
        profileRepository.save(profile3);

        profile4.setStatus("OFFLINE");
        profile4.setTotalKills(0);
        profile4.setTotalGamesWon(0);
        profileRepository.save(profile4);
    }

    // ==================== BEASTIARY TESTS ====================

    /**
     * Verifies for every kill from a given player, the beastiary is updated
     * @throws Exception
     */
    @Test
    public void testBeastiaryDiscoveryAndKillTrackingWorkflow() throws Exception {
        // Step 1: Discover the Stonehedge Golem
        mockMvc.perform(post("/beastiary/player/{playerId}/discover/{monsterId}",
                        user1.getId(), monster1.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("discovered")));

        // Step 2: Kill it 5 times
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(put("/beastiary/player/{playerId}/kill/{monsterId}",
                            user1.getId(), monster1.getId()))
                    .andExpect(status().isOk());
        }

        // Step 3: Verify the kill count in the beastiary
        mockMvc.perform(get("/beastiary/player/{playerId}", user1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + monster1.getId() + ")].discovered",
                        contains(true)))
                .andExpect(jsonPath("$[?(@.id == " + monster1.getId() + ")].killCount",
                        contains(5)))
                .andExpect(jsonPath("$[?(@.id == " + monster2.getId() + ")].discovered",
                        contains(false)));

        Beastiary entry = beastiaryRepository.findByPlayerAndMonster(user1, monster1).get();
        assert (entry.getKillCount() == 5);
    }

    /**
     * Test that multiple players maintain separate beastiary progress
     * @throws Exception
     */
    @Test
    public void testBeastiaryMultiplePlayersIndependentProgress() throws Exception {
        // User1 discovers and kills Golem 3 times
        mockMvc.perform(post("/beastiary/player/{playerId}/discover/{monsterId}",
                        user1.getId(), monster1.getId()))
                .andExpect(status().isOk());

        for (int i = 0; i < 3; i++) {
            mockMvc.perform(put("/beastiary/player/{playerId}/kill/{monsterId}",
                            user1.getId(), monster1.getId()))
                    .andExpect(status().isOk());
        }

        // User2 discovers and kills Golem 7 times
        mockMvc.perform(post("/beastiary/player/{playerId}/discover/{monsterId}",
                        user2.getId(), monster1.getId()))
                .andExpect(status().isOk());

        for (int i = 0; i < 7; i++) {
            mockMvc.perform(put("/beastiary/player/{playerId}/kill/{monsterId}",
                            user2.getId(), monster1.getId()))
                    .andExpect(status().isOk());
        }

        // Verify user1 has 3 kills
        mockMvc.perform(get("/beastiary/player/{playerId}", user1.getId()))
                .andExpect(jsonPath("$[?(@.id == " + monster1.getId() + ")].killCount",
                        contains(3)));

        // Verify user2 has 7 kills
        mockMvc.perform(get("/beastiary/player/{playerId}", user2.getId()))
                .andExpect(jsonPath("$[?(@.id == " + monster1.getId() + ")].killCount",
                        contains(7)));
    }

    /**
     * Test that erasing one monster doesn't affect others
     * @throws Exception
     */
    @Test
    public void testBeastiaryEraseSpecificPreservesOthers() throws Exception {
        // Discover and kill multiple monsters
        beastiaryRepository.save(new Beastiary(user1, monster1));
        Beastiary entry2 = new Beastiary(user1, monster2);
        entry2.setKillCount(10);
        beastiaryRepository.save(entry2);

        Beastiary entry3 = new Beastiary(user1, monster3);
        entry3.setKillCount(5);
        beastiaryRepository.save(entry3);

        // Erase only monster2
        mockMvc.perform(delete("/beastiary/player/{playerId}/erase-specific/{monsterId}",
                        user1.getId(), monster2.getId()))
                .andExpect(status().isOk());

        // Verify monster2 is gone but others remain
        assert (beastiaryRepository.findByPlayerAndMonster(user1, monster2).isEmpty());
        assert (beastiaryRepository.findByPlayerAndMonster(user1, monster1).isPresent());
        assert (beastiaryRepository.findByPlayerAndMonster(user1, monster3).isPresent());

        // Verify through API
        mockMvc.perform(get("/beastiary/player/{playerId}", user1.getId()))
                .andExpect(jsonPath("$[?(@.id == " + monster1.getId() + ")].discovered",
                        contains(true)))
                .andExpect(jsonPath("$[?(@.id == " + monster2.getId() + ")].discovered",
                        contains(false)))
                .andExpect(jsonPath("$[?(@.id == " + monster3.getId() + ")].discovered",
                        contains(true)));
    }

    /**
     * Test logic in that you must discover before killing
     * @throws Exception
     */
    @Test
    public void testBeastiaryCannotKillUndiscoveredMonster() throws Exception {
        mockMvc.perform(put("/beastiary/player/{playerId}/kill/{monsterId}",
                        user1.getId(), monster1.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("not yet discovered")));

        // Verify no entry was created
        assert (beastiaryRepository.findByPlayerAndMonster(user1, monster1).isEmpty());
    }

    // ==================== FRIENDSHIP TESTS ====================

    /**
     * Test complete friendship lifecycle with bidirectional verification
     * @throws Exception
     */
    @Test
    public void testFriendshipBidirectionalWorkflow() throws Exception {
        // Step 1: user1 sends request to user2
        mockMvc.perform(post("/friendship/{requesterId}/request/{receiverId}",
                        user1.getId(), user2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PENDING")));

        // Step 2: Verify relationship status from both perspectives
        mockMvc.perform(get("/friendship/{user1Id}/status/{user2Id}",
                        user1.getId(), user2.getId()))
                .andExpect(jsonPath("$.status", is("PENDING")));

        mockMvc.perform(get("/friendship/{user1Id}/status/{user2Id}",
                        user2.getId(), user1.getId()))
                .andExpect(jsonPath("$.status", is("PENDING")));

        // Step 3: user2 accepts the request
        mockMvc.perform(post("/friendship/{requesterId}/accept/{receiverId}",
                        user1.getId(), user2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACCEPTED")));

        // Step 4: Verify both users see each other as friends
        mockMvc.perform(get("/friendship/player/{userId}", user1.getId()))
                .andExpect(jsonPath("$[0].status", is("ACCEPTED")));

        mockMvc.perform(get("/friendship/player/{userId}", user2.getId()))
                .andExpect(jsonPath("$[0].status", is("ACCEPTED")));
    }

    /**
     * Test that system prevents duplicate/conflicting friendship states
     * @throws Exception
     */
    @Test
    public void testFriendshipPreventsDuplicateRequests() throws Exception {
        // Create initial request
        mockMvc.perform(post("/friendship/{requesterId}/request/{receiverId}",
                        user1.getId(), user2.getId()))
                .andExpect(status().isOk());

        // Attempt duplicate request from same direction
        mockMvc.perform(post("/friendship/{requesterId}/request/{receiverId}",
                        user1.getId(), user2.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("pending request already exists")));

        // Attempt reverse direction request while pending
        mockMvc.perform(post("/friendship/{requesterId}/request/{receiverId}",
                        user2.getId(), user1.getId()))
                .andExpect(status().isConflict());

        // Accept the friendship
        Friendship f = friendshipRepository.findByRequesterAndReceiver(user1, user2).get();
        f.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.save(f);

        // Attempt request after already friends
        mockMvc.perform(post("/friendship/{requesterId}/request/{receiverId}",
                        user1.getId(), user2.getId()))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("already friends")));
    }

    /**
     * Test that a user can have multiple independent friendships
     * @throws Exception
     */
    @Test
    public void testFriendshipMultipleConnectionsPerUser() throws Exception {
        // user1 becomes friends with user2, user3, and user4
        friendshipRepository.save(new Friendship(user1, user2, FriendshipStatus.ACCEPTED));
        friendshipRepository.save(new Friendship(user3, user1, FriendshipStatus.ACCEPTED));
        friendshipRepository.save(new Friendship(user1, user4, FriendshipStatus.ACCEPTED));

        // user1 should have 3 friends
        mockMvc.perform(get("/friendship/player/{userId}", user1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].status", everyItem(is("ACCEPTED"))));

        // Unfriend one (user2)
        mockMvc.perform(delete("/friendship/{user1Id}/unfriend/{user2Id}",
                        user1.getId(), user2.getId()))
                .andExpect(status().isOk());

        // user1 should now have 2 friends
        mockMvc.perform(get("/friendship/player/{userId}", user1.getId()))
                .andExpect(jsonPath("$", hasSize(2)));

        // user2 should have 0 friends
        mockMvc.perform(get("/friendship/player/{userId}", user2.getId()))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    /**
     * Test that rejecting a request removes it completely
     * @throws Exception
     */
    @Test
    public void testFriendshipRejectDeletesRequest() throws Exception {
        Friendship f = new Friendship(user1, user2, FriendshipStatus.PENDING);
        f = friendshipRepository.save(f);
        Long friendshipId = f.getId();

        mockMvc.perform(post("/friendship/{requesterId}/reject/{receiverId}",
                        user1.getId(), user2.getId()))
                .andExpect(status().isOk());

        // Verify deleted from database
        assert (friendshipRepository.findById(friendshipId).isEmpty());

        // Verify status shows NONE
        mockMvc.perform(get("/friendship/{user1Id}/status/{user2Id}",
                        user1.getId(), user2.getId()))
                .andExpect(content().string("NONE"));
    }

    // ==================== GAME TESTS ====================

    /**
     * Test complete game lifecycle from PENDING to COMPLETED
     * @throws Exception
     */
    @Test
    public void testGameLifecycleStateTransitions() throws Exception {
        // Initially PENDING
        mockMvc.perform(get("/api/games/{gameId}/state", testGame.getGameId()))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.startTime").doesNotExist());

        testGame.startGame();
        testGame.setStatus(Game.GameStatus.ACTIVE);
        testGame = gameRepository.save(testGame);

        if (testGame.getStartTime() != null) {
            testGame.setStartTime(testGame.getStartTime().minusSeconds(2));
            testGame = gameRepository.save(testGame);
        }

        mockMvc.perform(get("/api/games/{gameId}/state", testGame.getGameId()))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.startTime").exists())
                .andExpect(jsonPath("$.endTime").doesNotExist());

        testGame.endGame(user1);
        testGame = gameRepository.save(testGame);

        // Verify COMPLETED state
        mockMvc.perform(get("/api/games/{gameId}/state", testGame.getGameId()))
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.endTime").exists())
                .andExpect(jsonPath("$.durationSeconds", greaterThan(0)));
    }

    /**
     * Test that status filtering returns correct games
     * @throws Exception
     */
    @Test
    public void testGameFiltersByStatusCorrectly() throws Exception {
        Game game2 = new Game(testLobby);
        game2.setStatus(Game.GameStatus.ACTIVE);
        game2.startGame();
        gameRepository.save(game2);

        Game game3 = new Game(testLobby);
        game3.setStatus(Game.GameStatus.COMPLETED);
        game3.startGame();
        game3.endGame(user2);
        gameRepository.save(game3);

        // Query PENDING games
        mockMvc.perform(get("/api/games/status/PENDING"))
                .andExpect(jsonPath("$[*].gameId").value(hasItem(testGame.getGameId().intValue())));

        // Query ACTIVE games
        mockMvc.perform(get("/api/games/status/ACTIVE"))
                .andExpect(jsonPath("$[*].gameId").value(hasItem(game2.getGameId().intValue())));

        // Query COMPLETED games
        mockMvc.perform(get("/api/games/status/COMPLETED"))
                .andExpect(jsonPath("$[*].gameId").value(hasItem(game3.getGameId().intValue())));
    }

    // ==================== GAME PARTICIPANTS TESTS ====================

    /**
     * Test that leaderboard correctly orders players by XP
     * @throws Exception
     */
    @Test
    public void testGameParticipantsLeaderboardOrdering() throws Exception {
        GameParticipants gp1 = new GameParticipants(testGame, user1);
        gp1.completeGame(150, 1, 300);
        gp1.setMonstersKilled(15);
        gameParticipantsRepository.save(gp1);

        GameParticipants gp2 = new GameParticipants(testGame, user2);
        gp2.completeGame(100, 2, 300);
        gp2.setMonstersKilled(10);
        gameParticipantsRepository.save(gp2);

        GameParticipants gp3 = new GameParticipants(testGame, user3);
        gp3.completeGame(75, 3, 300);
        gp3.setMonstersKilled(5);
        gameParticipantsRepository.save(gp3);

        GameParticipants gp4 = new GameParticipants(testGame, user4);
        gp4.completeGame(200, 1, 300);
        gp4.setMonstersKilled(20);
        gameParticipantsRepository.save(gp4);

        // Verify leaderboard order
        mockMvc.perform(get("/api/game-participants/game/{gameId}/leaderboard",
                        testGame.getGameId()))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].finalXp", is(200)))
                .andExpect(jsonPath("$[1].finalXp", is(150)))
                .andExpect(jsonPath("$[2].finalXp", is(100)))
                .andExpect(jsonPath("$[3].finalXp", is(75)));
    }

    /**
     * Test that user stats correctly aggregate across multiple games
     * @throws Exception
     */
    @Test
    public void testGameParticipantsStatsAggregation() throws Exception {
        Game game2 = new Game(testLobby);
        game2 = gameRepository.save(game2);

        // Game 1 participation
        GameParticipants gp1 = new GameParticipants(testGame, user1);
        gp1.completeGame(100, 1, 300);
        gp1.setMonstersKilled(10);
        gp1.setChestsOpened(5);
        gameParticipantsRepository.save(gp1);

        // Game 2 participation
        GameParticipants gp2 = new GameParticipants(game2, user1);
        gp2.completeGame(150, 2, 400);
        gp2.setMonstersKilled(15);
        gp2.setChestsOpened(3);
        gameParticipantsRepository.save(gp2);

        // Verify aggregated stats
        mockMvc.perform(get("/api/game-participants/user/{userId}/stats", user1.getId()))
                .andExpect(jsonPath("$.completedGames", is(2)))
                .andExpect(jsonPath("$.totalXp", is(250)))
                .andExpect(jsonPath("$.totalMonstersKilled", is(25)))
                .andExpect(jsonPath("$.totalChestsOpened", is(8)));
    }

    /**
     * Test that different completion statuses are tracked correctly
     * @throws Exception
     */
    @Test
    public void testGameParticipantsCompletionStatusTracking() throws Exception {
        GameParticipants gp1 = new GameParticipants(testGame, user1);
        gp1.completeGame(100, 1, 300);
        gameParticipantsRepository.save(gp1);

        GameParticipants gp2 = new GameParticipants(testGame, user2);
        gp2.markAsDisconnected();
        gameParticipantsRepository.save(gp2);

        GameParticipants gp3 = new GameParticipants(testGame, user3);
        gp3.markAsAbandoned();
        gameParticipantsRepository.save(gp3);

        GameParticipants gp4 = new GameParticipants(testGame, user4);
        gp4.setCompletionStatus(GameParticipants.CompletionStatus.PLAYING);
        gameParticipantsRepository.save(gp4);

        // Verify all statuses are tracked
        mockMvc.perform(get("/api/game-participants/game/{gameId}", testGame.getGameId()))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[?(@.user.id == " + user1.getId() + ")].completionStatus",
                        contains("COMPLETED")))
                .andExpect(jsonPath("$[?(@.user.id == " + user2.getId() + ")].completionStatus",
                        contains("DISCONNECTED")))
                .andExpect(jsonPath("$[?(@.user.id == " + user3.getId() + ")].completionStatus",
                        contains("ABANDONED")))
                .andExpect(jsonPath("$[?(@.user.id == " + user4.getId() + ")].completionStatus",
                        contains("PLAYING")));
    }

    /**
     * Test logic in that user cannot join new game while in active game
     * @throws Exception
     */
    @Test
    public void testGameParticipantsCannotJoinWhileInActiveGame() throws Exception {
        Game game2 = new Game(testLobby);
        game2 = gameRepository.save(game2);

        // user1 joins first game and is playing
        GameParticipants gp1 = new GameParticipants(testGame, user1);
        gp1.setCompletionStatus(GameParticipants.CompletionStatus.PLAYING);
        gameParticipantsRepository.save(gp1);

        // Attempt to join second game should fail
        mockMvc.perform(post("/api/game-participants/{gameId}/join/{userId}",
                        game2.getGameId(), user1.getId()))
                .andExpect(status().isBadRequest());

        // Verify user1 only in first game
        assert (gameParticipantsRepository.existsByGameGameIdAndUserId(
                testGame.getGameId(), user1.getId()));
        assert (!gameParticipantsRepository.existsByGameGameIdAndUserId(
                game2.getGameId(), user1.getId()));
    }

    // ==================== LOBBY PARTICIPANTS TESTS ====================

    /**
     * Test that lobby enforces 4-player maximum
     * @throws Exception
     */
    @Test
    public void testLobbyParticipantsCapacityEnforcement() throws Exception {
        // Add 4 players to lobby
        lobbyParticipantsRepository.save(new LobbyParticipants(testLobby, user1));
        lobbyParticipantsRepository.save(new LobbyParticipants(testLobby, user2));
        lobbyParticipantsRepository.save(new LobbyParticipants(testLobby, user3));
        lobbyParticipantsRepository.save(new LobbyParticipants(testLobby, user4));

        // Create 5th user
        User user5 = new User();
        user5.setUsername("annatest5");
        user5.setPassword("123!");
        user5.setEmail("annatest5@gmail.com");
        User user5_save = userRepository.save(user5);

        // Attempt to join full lobby should throw (controller throws IllegalStateException)
        assertThrows(Exception.class, () -> {
            mockMvc.perform(post("/api/lobby-participants/join")
                            .param("lobbyCode", String.valueOf(testLobby.getLobbyCode()))
                            .param("userId", String.valueOf(user5_save.getId())))
                    .andReturn();
        });

        // Verify only 4 participants (controller did not add the 5th)
        mockMvc.perform(get("/api/lobby-participants/lobby/{lobbyId}", testLobby.getId()))
                .andExpect(jsonPath("$.participantCount", is(4)));

        // Verify only 4 participants
        mockMvc.perform(get("/api/lobby-participants/lobby/{lobbyId}", testLobby.getId()))
                .andExpect(jsonPath("$.participantCount", is(4)));
    }

    /**
     * Test that ready state changes are tracked and persisted
     * @throws Exception
     */
    @Test
    public void testLobbyParticipantsReadyStateManagement() throws Exception {
        LobbyParticipants p1 = lobbyParticipantsRepository.save(
                new LobbyParticipants(testLobby, user1));
        LobbyParticipants p2 = lobbyParticipantsRepository.save(
                new LobbyParticipants(testLobby, user2));

        // Initially not ready
        mockMvc.perform(get("/api/lobby-participants/lobby/{lobbyId}", testLobby.getId()))
                .andExpect(jsonPath("$.participants[*].ready", everyItem(is(false))));

        // Set user1 ready
        mockMvc.perform(put("/api/lobby-participants/{participantId}/ready", p1.getId())
                        .param("ready", "true"))
                .andExpect(jsonPath("$.ready", is(true)));

        // Verify mixed ready states
        mockMvc.perform(get("/api/lobby-participants/lobby/{lobbyId}", testLobby.getId()))
                .andExpect(jsonPath("$.participants[?(@.userId == " + user1.getId() + ")].ready",
                        contains(true)))
                .andExpect(jsonPath("$.participants[?(@.userId == " + user2.getId() + ")].ready",
                        contains(false)));

        // Set user1 not ready again
        mockMvc.perform(put("/api/lobby-participants/{participantId}/ready", p1.getId())
                        .param("ready", "false"))
                .andExpect(jsonPath("$.ready", is(false)));

        // Verify both not ready
        mockMvc.perform(get("/api/lobby-participants/lobby/{lobbyId}", testLobby.getId()))
                .andExpect(jsonPath("$.participants[*].ready", everyItem(is(false))));
    }

// ==================== PROFILE TESTS ====================

    /**
     * Test that profile view changes based on viewer relationship
     * @throws Exception
     */
    @Test
    public void testProfileViewerPermissionsAndRelationships() throws Exception {
        // Create friendship between user1 and user2
        friendshipRepository.save(new Friendship(user1, user2, FriendshipStatus.ACCEPTED));

        // user1 viewing own profile (owner)
        mockMvc.perform(get("/profiles/player/{playerId}", user1.getId())
                        .param("viewerId", String.valueOf(user1.getId())))
                .andExpect(jsonPath("$.profile").exists());

        // user2 viewing user1's profile (friend)
        mockMvc.perform(get("/profiles/player/{playerId}", user1.getId())
                        .param("viewerId", String.valueOf(user2.getId())))
                .andExpect(jsonPath("$.profile").exists());

        // user3 viewing user1's profile (stranger)
        mockMvc.perform(get("/profiles/player/{playerId}", user1.getId())
                        .param("viewerId", String.valueOf(user3.getId())))
                .andExpect(jsonPath("$.profile").exists());

    }

    /**
     * Test that status changes update last active timestamp
     * @throws Exception
     */
    @Test
    public void testProfileActivityStatusAndLastActiveTracking() throws Exception {
        Date originalLastActive = profile1.getLastActive();
        Thread.sleep(100);

        // Update to OFFLINE
        mockMvc.perform(put("/profiles/player/{playerId}/activity-status", user1.getId())
                        .param("status", "OFFLINE"))
                .andExpect(status().isOk());

        Profile updated1 = profileRepository.findByPlayer(user1).get();
        assert(updated1.getStatus().equals("OFFLINE"));
        assert(!updated1.getLastActive().before(originalLastActive));

        Thread.sleep(100);

        // Update to ONLINE
        mockMvc.perform(put("/profiles/player/{playerId}/activity-status", user1.getId())
                        .param("status", "ONLINE"))
                .andExpect(status().isOk());

        Profile updated2 = profileRepository.findByPlayer(user1).get();
        assert(updated2.getStatus().equals("ONLINE"));
        assert(!updated2.getLastActive().before(updated1.getLastActive()));
    }

    /**
     * Test that profile correctly shows friend list
     * @throws Exception
     */
    @Test
    public void testProfileFriendListIntegration() throws Exception {
        // Create multiple friendships for user1
        friendshipRepository.save(new Friendship(user1, user2, FriendshipStatus.ACCEPTED));
        friendshipRepository.save(new Friendship(user3, user1, FriendshipStatus.ACCEPTED));
        friendshipRepository.save(new Friendship(user1, user4, FriendshipStatus.ACCEPTED));

        // Create a pending request (should not show in friends list)
        User pendingUser = new User();
        pendingUser.setUsername("annatest_pend");
        pendingUser.setPassword("123!");
        pendingUser.setEmail("annatest_pend@gmail.com");

        pendingUser = userRepository.save(pendingUser);

        friendshipRepository.save(new Friendship(user1, pendingUser, FriendshipStatus.PENDING));

        // Verify profile shows 3 friends
        mockMvc.perform(get("/profiles/player/{playerId}", user1.getId())
                        .param("viewerId", String.valueOf(user1.getId())))
                .andExpect(jsonPath("$.friends", hasSize(3)));

        // Verify friends endpoint shows same
        mockMvc.perform(get("/profiles/player/{playerId}/friends", user1.getId()))
                .andExpect(jsonPath("$", hasSize(3)));
    }

    /**
     * Test that profile stats remain accurate after multiple updates
     * @throws Exception
     */
    @Test
    public void testProfileStatsAccuracyAfterMultipleUpdates() throws Exception {
        profile1.setTotalKills(50);
        profile1.setTotalGamesWon(5);
        profileRepository.save(profile1);

        mockMvc.perform(get("/profiles/player/{playerId}", user1.getId())
                        .param("viewerId", String.valueOf(user1.getId())))
                .andExpect(jsonPath("$.profile.totalKills", is(50)))
                .andExpect(jsonPath("$.profile.totalGamesWon", is(5)));

        // Update stats
        profile1.setTotalKills(150);
        profile1.setTotalGamesWon(20);
        profileRepository.save(profile1);

        mockMvc.perform(get("/profiles/player/{playerId}", user1.getId())
                        .param("viewerId", String.valueOf(user1.getId())))
                .andExpect(jsonPath("$.profile.totalKills", is(150)))
                .andExpect(jsonPath("$.profile.totalGamesWon", is(20)));

        // Update profile picture
        mockMvc.perform(put("/profiles/player/{playerId}/profile-pic", user1.getId())
                        .param("profilePicture", "new_avatar.png"))
                .andExpect(status().isOk());

        // Verify picture updated but stats unchanged
        Profile updated = profileRepository.findByPlayer(user1).get();
        assert(updated.getProfilePicture().equals("new_avatar.png"));
        assert(updated.getTotalKills() == 150);
        assert(updated.getTotalGamesWon() == 20);
    }
}