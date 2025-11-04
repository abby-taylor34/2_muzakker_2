package com.mimicry.Lobbies;

import com.mimicry.Game.Game;
import com.mimicry.Game.GameStatus;
import com.mimicry.Lobbies.LobbiesDTOs.*;
import com.mimicry.LobbyParticipants.LobbyParticipants;
import com.mimicry.LobbyParticipants.LobbyParticipantsRepository;
import com.mimicry.Game.GameRepository;
import com.mimicry.GameParticipants.GameParticipants;
import com.mimicry.GameParticipants.GameParticipantsRepository;
import com.mimicry.UserStats.GameResult;
import com.mimicry.UserStats.UserStatsRepository;
import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import com.mimicry.Maps.Maps;
import com.mimicry.Maps.MapsRepository;
import com.mimicry.UserStats.UserStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * WebSocket controller responsible for handling lobby and game-related interactions.
 *
 * This controller manages:
 *     Lobby creation, joining, leaving, ready toggles, and character selection
 *     Game session management including starting games, player movement, attacks, and interactions
 *     Subscription endpoints for lobby and game state updates
 *     Broadcasting events to connected clients via WebSocket messaging
 * Uses in-memory state for active games and lobby subscriptions.
 *
 * Author: Anna Hlusak
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class LobbyWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final LobbiesRepository lobbiesRepository;
    private final LobbyParticipantsRepository lobbyParticipantsRepository;
    private final GameRepository gameRepository;
    private final GameParticipantsRepository gameParticipantsRepository;
    private final UserStatsRepository userStatsRepository;
    private final UserStatsService userStatsService;
    private final UserRepository userRepository;
    private final MapsRepository mapsRepository;

    /** Map storing active game states keyed by game ID. */
    private final Map<Long, ActiveGameStatus> activeGames = new ConcurrentHashMap<Long, ActiveGameStatus>();

    /** Map storing lobby subscriptions keyed by lobby ID. */
    private final Map<Long, Set<Long>> lobbySubscriptions = new ConcurrentHashMap<Long, Set<Long>>();

    /** --------- LOBBY MANAGEMENT --------- **/

    /**
     * Handles lobby creation requests. Also, creates a new lobby with the given parameters, adds the requesting user as the owner
     * and participant, and broadcasts the lobby creation event back to the owner.
     *
     * @param payload a map containing "userId", "lobbyName", and optional "isPrivate" keys
     */
    @MessageMapping("/lobby/create")
    @Transactional
    public void createLobby(@Payload Map<String, Object> payload) {
        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            String lobbyName = (String) payload.get("lobbyName");
            boolean isPrivate = (Boolean) payload.getOrDefault("isPrivate", false);

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Lobbies lobby = new Lobbies(userId, isPrivate);
            if (lobbyName != null) lobby.setName(lobbyName);
            lobby = lobbiesRepository.save(lobby);

            LobbyParticipants participant = new LobbyParticipants(lobby, user);
            lobbyParticipantsRepository.save(participant);

            Map<String, Object> response = Map.of(
                    "type", "LOBBY_CREATED",
                    "lobbyId", lobby.getId(),
                    "lobbyCode", lobby.getLobbyCode(),
                    "lobbyName", lobby.getName(),
                    "isPrivate", lobby.isPrivate(),
                    "ownerId", lobby.getOwnerId()
            );

            messagingTemplate.convertAndSendToUser(
                    userId.toString(), "/queue/lobby/events", response);

            log.info("Lobby created: {} by user {}", lobby.getId(), userId);

        } catch (Exception e) {
            log.error("Error creating lobby: {}", e.getMessage());
            sendError((Long) payload.get("userId"), "LOBBY_CREATE_FAILED", e.getMessage());
        }
    }

    /**
     * Handles requests for a user to join a lobby. Checks lobby availability, ensures the user is not already a participant, adds the user,
     * updates lobby state, and broadcasts the updated state to all participants.
     *
     * @param request the join request containing userId and lobbyCode
     */
    @MessageMapping("/lobby/join")
    @Transactional
    public void joinLobby(@Payload LobbyJoinRequest request) {
        try {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Lobbies lobby = lobbiesRepository.findByLobbyCode(request.getLobbyCode())
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));

            if (lobby.getStatus() != Lobbies.LobbyStatus.WAITING) {
                throw new RuntimeException("Lobby is not accepting players");
            }

            if (!lobby.addPlayer()) {
                throw new RuntimeException("Lobby is full");
            }

            if (lobbyParticipantsRepository.existsByLobbyIdAndUserId((long) lobby.getId(), user.getId())) {
                throw new RuntimeException("Already in this lobby");
            }

            LobbyParticipants participant = new LobbyParticipants(lobby, user);
            lobbyParticipantsRepository.save(participant);
            lobbiesRepository.save(lobby);

            broadcastLobbyState((long) lobby.getId());

            log.info("User {} joined lobby {}", user.getId(), lobby.getId());

        } catch (Exception e) {
            log.error("Error joining lobby: {}", e.getMessage());
            sendError(request.getUserId(), "LOBBY_JOIN_FAILED", e.getMessage());
        }
    }

    /**
     * Toggles the ready state of a lobby participant. Updates the participant's ready status, broadcasts the change, and checks if the game
     * should auto-start.
     *
     * @param request the ready toggle request containing lobbyId, userId, and ready state
     */
    @MessageMapping("/lobby/ready")
    @Transactional
    public void toggleReady(@Payload ReadyToggleRequest request) {
        try {
            LobbyParticipants participant = lobbyParticipantsRepository
                    .findByLobbyIdAndUserId(request.getLobbyId(), request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Participant not found"));

            participant.setReady(request.isReady());
            lobbyParticipantsRepository.save(participant);

            Map<String, Object> readyEvent = Map.of(
                    "type", "PLAYER_READY_CHANGED",
                    "userId", request.getUserId(),
                    "ready", request.isReady(),
                    "lobbyId", request.getLobbyId()
            );

            messagingTemplate.convertAndSend(
                    "/topic/lobby/" + request.getLobbyId() + "/events", readyEvent);

            checkAutoStartConditions(request.getLobbyId());

            log.debug("Player {} ready state: {}", request.getUserId(), request.isReady());

        } catch (Exception e) {
            log.error("Error toggling ready: {}", e.getMessage());
            sendError(request.getUserId(), "READY_TOGGLE_FAILED", e.getMessage());
        }
    }

    /**
     * Starts a game session for the specified lobby. Only the lobby owner can start the game. Initializes game session, converts lobby participants
     * to game participants, selects a map, and broadcasts the game start event.
     *
     * @param request the start game request containing lobbyId and userId
     */
    @MessageMapping("/lobby/start")
    @Transactional
    public void startGame(@Payload StartGameRequest request) {
        try {
            Lobbies lobby = lobbiesRepository.findById(request.getLobbyId())
                    .orElseThrow(() -> new RuntimeException("Lobby not found"));

            if (!lobby.getOwnerId().equals(request.getUserId())) {
                throw new RuntimeException("Only lobby owner can start the game");
            }

            startGameSession(lobby);

        } catch (Exception e) {
            log.error("Error starting game: {}", e.getMessage());
            sendError(request.getUserId(), "GAME_START_FAILED", e.getMessage());
        }
    }

    /**
     * THIS IS A WORK-IN-PROGRESS!
     * Handles character customization as per the cosmetics shop for a lobby participant. Broadcasts the selected character to all lobby participants.
     *
     * @param request the character selection request containing lobbyId, userId, and characterDecal
     */
    @MessageMapping("/lobby/character")
    @Transactional
    public void selectCharacter(@Payload CharacterSelectRequest request) {
        try {
            LobbyParticipants participant = lobbyParticipantsRepository
                    .findByLobbyIdAndUserId(request.getLobbyId(), request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Participant not found"));

            // Something here to "add" piece?

            lobbyParticipantsRepository.save(participant);

            // Broadcast character selection
            Map<String, Object> characterEvent = Map.of(
                    "type", "CHARACTER_SELECTED",
                    "userId", request.getUserId(),
                    "characterDecal", request.getCharacterDecal(),
                    "lobbyId", request.getLobbyId()
            );

            messagingTemplate.convertAndSend(
                    "/topic/lobby/" + request.getLobbyId() + "/events", characterEvent);

        } catch (Exception e) {
            log.error("Error selecting character: {}", e.getMessage());
            sendError(request.getUserId(), "CHARACTER_SELECT_FAILED", e.getMessage());
        }
    }

    /**
     * Handles a user leaving a lobby. Removes the participant, updates the lobby, and broadcasts the leave event.
     *
     * @param payload a map containing "userId" and "lobbyId"
     */
    @MessageMapping("/lobby/leave")
    @Transactional
    public void leaveLobby(@Payload Map<String, Object> payload) {
        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            Long lobbyId = Long.valueOf(payload.get("lobbyId").toString());

            LobbyParticipants participant = lobbyParticipantsRepository
                    .findByLobbyIdAndUserId(lobbyId, userId)
                    .orElseThrow(() -> new RuntimeException("Participant not found"));

            Lobbies lobby = participant.getLobby();

            lobbyParticipantsRepository.delete(participant);
            lobby.removePlayer();
            lobbiesRepository.save(lobby);

            Map<String, Object> leaveEvent = Map.of(
                    "type", "PLAYER_LEFT",
                    "userId", userId,
                    "lobbyId", lobbyId
            );

            messagingTemplate.convertAndSend(
                    "/topic/lobby/" + lobbyId + "/events", leaveEvent);

            broadcastLobbyState(lobbyId);

            log.info("User {} left lobby {}", userId, lobbyId);

        } catch (Exception e) {
            log.error("Error leaving lobby: {}", e.getMessage());
            sendError((Long) payload.get("userId"), "LOBBY_LEAVE_FAILED", e.getMessage());
        }
    }

    /** ------------ GAME MANAGEMENT -------------- **/

    /**
     * Handles movement updates for a player during an active game session. Updates the in-memory position state and broadcasts the movement to all players.
     * Also checks for interactions triggered by movement.
     *
     * @param request the movement request containing gameId, userId, position, and direction
     */
    @MessageMapping("/game/move")
    @Transactional
    public void handleMovement(@Payload MovementRequest request) {
        try {
            Game game = gameRepository.findById(request.getGameId())
                    .orElseThrow(() -> new RuntimeException("Game session not found"));

            if (game.getStatus() != GameStatus.ACTIVE) {
                throw new RuntimeException("Game is not active");
            }

            GameParticipants participant = gameParticipantsRepository
                    .findByGame_GameIdAndUser_Id(request.getGameId(), request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Participant not found"));

            if (!participant.isAlive()) {
                throw new RuntimeException("Player is not alive");
            }

            ActiveGameStatus gameState = activeGames.get(request.getGameId());
            if (gameState != null) {
                gameState.updatePlayerPosition(request.getUserId(), request.getPosition(), request.getDirection());
            }

            Map<String, Object> movementEvent = Map.of(
                    "type", "PLAYER_MOVED",
                    "userId", request.getUserId(),
                    "position", request.getPosition(),
                    "direction", request.getDirection(),
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/game/" + request.getGameId() + "/events", movementEvent);

            checkPlayerInteractions(request.getGameId(), request.getUserId(), request.getPosition());

        } catch (Exception e) {
            log.error("Error handling movement: {}", e.getMessage());
            sendError(request.getUserId(), "MOVEMENT_FAILED", e.getMessage());
        }
    }

    /**
     * Handles attack actions performed by a player during an active game. Determines targets in range, applies kills and experience gains,
     * broadcasts kill events, and checks if the game should end.
     *
     * @param request the attack request containing gameId and userId
     */
    @MessageMapping("/game/attack")
    @Transactional
    public void handleAttack(@Payload AttackRequest request) {
        try {
            Game game = gameRepository.findById(request.getGameId())
                    .orElseThrow(() -> new RuntimeException("Game not found"));

            ActiveGameStatus gameState = activeGames.get(request.getGameId());
            if (gameState == null) {
                throw new RuntimeException("Game state not found");
            }

            GameParticipants attacker = gameParticipantsRepository
                    .findByGame_GameIdAndUser_Id(request.getGameId(), request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Participant not found"));

            if (!attacker.isAlive()) {
                throw new RuntimeException("Player is not alive");
            }

            // Find targets in range - this is simplified
            // In real implementation, we'll need to get actual GameParticipants entities
            List<GameParticipants> potentialTargets = gameParticipantsRepository
                    .findByGame_GameId(request.getGameId());

            for (GameParticipants target : potentialTargets) {
                if (!target.getUser().getId().equals(request.getUserId()) &&
                        target.isAlive() &&
                        isInRange(attacker, target, 2.0f)) { // Simplified range check

                    // Target dies
                    target.recordDeath();
                    gameParticipantsRepository.save(target);

                    // Attacker gets kill
                    attacker.recordKill();
                    attacker.addExperience(50);
                    gameParticipantsRepository.save(attacker);

                    Map<String, Object> killEvent = Map.of(
                            "type", "PLAYER_KILLED",
                            "killerId", attacker.getUser().getId(),
                            "killerName", attacker.getUser().getUsername(),
                            "victimId", target.getUser().getId(),
                            "victimName", target.getUser().getUsername(),
                            "xpGained", 50
                    );

                    messagingTemplate.convertAndSend(
                            "/topic/game/" + request.getGameId() + "/events", killEvent);

                    checkGameEndConditions(request.getGameId());
                    break;
                }
            }

        } catch (Exception e) {
            log.error("Error handling attack: {}", e.getMessage());
            sendError(request.getUserId(), "ATTACK_FAILED", e.getMessage());
        }
    }

    private boolean isInRange(GameParticipants attacker, GameParticipants target, float range) {
        ActiveGameStatus gameState = activeGames.get(attacker.getGame().getGameId());
        if (gameState != null) {
            return true; // placeholder until Cole updates
        }
        return false;
    }

    /**
     * Handles opening of a chest by a player in-game. Determines if the chest is in range and available, applies
     * rewards or triggers game end for main chests, and broadcasts the event.
     *
     * @param request the chest open request containing gameId, userId, and chestId
     */
    @MessageMapping("/game/chest/open")
    @Transactional
    public void openChest(@Payload ChestOpenRequest request) {
        try {
            Game game = gameRepository.findById(request.getGameId())
                    .orElseThrow(() -> new RuntimeException("Game session not found"));

            ActiveGameStatus gameStatus = activeGames.get(request.getGameId());
            if (gameStatus == null) {
                throw new RuntimeException("Game state not found");
            }

            GameParticipants player = gameParticipantsRepository
                    .findByGame_GameIdAndUser_Id(request.getGameId(), request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Participant not found"));

            Chest chest = gameStatus.getChest(request.getChestId());
            if (chest == null || chest.isOpened()) {
                throw new RuntimeException("Chest not available");
            }

            if (!gameStatus.isInRange(player.getUser().getId(), chest.getId(), 1.5f)) {
                throw new RuntimeException("Chest not in range");
            }

            chest.setOpened(true);

            if (chest.getType() == Chest.ChestType.MAIN) {
                player.setHasMainChest(true);
                gameParticipantsRepository.save(player);
                endGame(request.getGameId(), player.getUser().getId(), "MAIN_CHEST");
            } else {
                player.addExperience(25);
                gameParticipantsRepository.save(player);

                Map<String, Object> chestEvent = Map.of(
                        "type", "CHEST_OPENED",
                        "userId", request.getUserId(),
                        "chestId", request.getChestId(),
                        "chestType", "SMALL",
                        "xpGained", 25
                );

                messagingTemplate.convertAndSend(
                        "/topic/game/" + request.getGameId() + "/events", chestEvent);
            }

        } catch (Exception e) {
            log.error("Error opening chest: {}", e.getMessage());
            sendError(request.getUserId(), "CHEST_OPEN_FAILED", e.getMessage());
        }
    }

    /**
     * Handles generic game actions such as item pickup, item use, or interaction.
     *
     * @param request the game action request containing actionType, gameId, userId, and relevant parameters
     */
    @MessageMapping("/game/action")
    @Transactional
    public void handleGameAction(@Payload GameActionRequest request) {
        try {
            // Handle various game actions (item pickup, use, etc.)
            switch (request.getActionType()) {
                case "PICKUP_ITEM":
                    handleItemPickup(request);
                    break;
                case "USE_ITEM":
                    handleItemUse(request);
                    break;
                case "INTERACT":
                    handleInteraction(request);
                    break;
                default:
                    throw new RuntimeException("Unknown action type: " + request.getActionType());
            }

        } catch (Exception e) {
            log.error("Error handling game action: {}", e.getMessage());
            sendError(request.getUserId(), "ACTION_FAILED", e.getMessage());
        }
    }

    /** ------------ SUBSCRIPTION HANDLERS -------------- **/

    /**
     * Subscribes a client to the current state of a lobby.
     *
     * @param lobbyId the lobby ID
     * @return a map representing the lobby state
     */
    @SubscribeMapping("/topic/lobby/{lobbyId}/state")
    public Map<String, Object> getLobbyState(@DestinationVariable Long lobbyId) {
        return createLobbyStateDTO(lobbyId);
    }

    /**
     * Subscribes a client to the current state of a game session.
     *
     * @param gameSessionId the game session ID
     * @return a map representing the game state
     */
    @SubscribeMapping("/topic/game/{gameSessionId}/state")
    public Map<String, Object> getGameState(@DestinationVariable Long gameSessionId) {
        return createGameStateDTO(gameSessionId);
    }

    /**
     * Returns any pending notifications for a user.
     *
     * @return a map containing notifications
     */
    @SubscribeMapping("/user/queue/notifications")
    public Map<String, Object> getUserNotifications() {
        // Return any pending notifications for the user
        return Map.of("type", "NOTIFICATIONS", "notifications", List.of());
    }

    /** ------------- PRIVATE HELPERS --------------- **/

    /**
     * Initializes a game session from a lobby, including map selection, game participants creation,
     * active game state initialization, and broadcasting start event.
     *
     * @param lobby the lobby to start a game for
     */
    private void startGameSession(Lobbies lobby) {
        try {
            List<Maps> maps = mapsRepository.findAll();
            if (maps.isEmpty()) {
                throw new RuntimeException("No maps available");
            }
            Maps selectedMap = maps.get(new java.util.Random().nextInt(maps.size()));

            Game game = new Game(lobby, selectedMap);
            game = gameRepository.save(game);

            List<LobbyParticipants> lobbyParticipants = lobbyParticipantsRepository
                    .findByLobbyId((long) lobby.getId());

            for (LobbyParticipants lp : lobbyParticipants) {
                GameParticipants gp = new GameParticipants(game, lp.getUser());
                gameParticipantsRepository.save(gp);
            }

            lobby.startGame(game);
            lobbiesRepository.save(lobby);

            game.startGame();
            gameRepository.save(game);

            ActiveGameState gameState = new ActiveGameState(game.getGameId());
            gameState.initializeGame(lobbyParticipants);
            activeGames.put(game.getGameId(), gameState);

            Map<String, Object> startEvent = Map.of(
                    "type", "GAME_STARTED",
                    "gameSessionId", game.getGameId(),
                    "mapId", selectedMap.getId(),
                    "mapName", selectedMap.getName(),
                    "lobbyId", lobby.getId()
            );

            messagingTemplate.convertAndSend(
                    "/topic/lobby/" + lobby.getId() + "/events", startEvent);

            startGameTimer(game.getGameId());

            log.info("Game session {} started for lobby {}", game.getGameId(), lobby.getId());

        } catch (Exception e) {
            log.error("Error starting game session: {}", e.getMessage());
            throw new RuntimeException("Failed to start game: " + e.getMessage());
        }
    }

    /**
     * Ends a game session, calculates placement and rewards, updates user stats, and broadcasts results.
     *
     * @param gameId the ID of the game session
     * @param winnerId the ID of the winning user
     * @param winCondition the condition under which the game ended (e.g., "MAIN_CHEST", "LAST_STANDING")
     */
    private void endGame(Long gameId, Long winnerId, String winCondition) {
        try {
            Game game = gameRepository.findById(gameId)
                    .orElseThrow(() -> new RuntimeException("Game not found"));

            List<GameParticipants> participants = gameParticipantsRepository
                    .findByGame_GameId(gameId);

            participants.sort((p1, p2) -> {
                if (p1.isAlive() && !p2.isAlive()) return -1;
                if (!p1.isAlive() && p2.isAlive()) return 1;
                return Integer.compare(p2.getScore(), p1.getScore());
            });

            int maxXp = participants.stream().mapToInt(GameParticipants::getExperienceGained).max().orElse(0);
            int[] placementBonuses = {20, 10, 5, 0};
            int baseCoins = 5;

            GameParticipants winner = participants.stream()
                    .filter(p -> p.getUser().getId().equals(winnerId))
                    .findFirst()
                    .orElse(participants.get(0));

            for (int i = 0; i < participants.size(); i++) {
                GameParticipants p = participants.get(i);
                p.setPlacement(i + 1);
                gameParticipantsRepository.save(p);

                boolean won = p.getPlacement() == 1;
                int gameDuration = game.getDurationSeconds() != null ? game.getDurationSeconds() : 300;

                int coinsEarned = baseCoins + (i < placementBonuses.length ? placementBonuses[i] : 0);

                updateUserStats(p, coinsEarned, won, gameDuration);
            }

            User winnerUser = userRepository.findById(winnerId).orElse(null);
            if (winnerUser != null) {
                game.setWinner(winnerUser);
            }

            game.endGame(winnerId);
            gameRepository.save(game);

            Lobbies lobby = game.getLobby();
            lobby.completeGame();
            lobbiesRepository.save(lobby);

            Map<String, Object> resultsEvent = createGameResultsDTO(gameId, participants, winCondition);
            messagingTemplate.convertAndSend(
                    "/topic/game/" + gameId + "/events", resultsEvent);

            activeGames.remove(gameId);

            log.info("Game session {} ended. Winner: {}", gameId, winnerId);

        } catch (Exception e) {
            log.error("Error ending game: {}", e.getMessage());
        }
    }

    /**
     * Updates the user statistics after a game for a given participant.
     *
     * @param participant the game participant
     * @param coinsEarned coins awarded
     * @param won true if the participant won the game
     * @param gameDurationSeconds total duration of the game
     */
    private void updateUserStats(GameParticipants participant, int coinsEarned, boolean won, int gameDurationSeconds) {
        try {
            GameResult gameResult = new GameResult.Builder()
                    .setWinner(won)
                    .setPlacement(participant.getPlacement())
                    .setKills(participant.getKills())
                    .setDeaths(participant.getDeaths())
                    .setCoinsEarned(coinsEarned)
                    .setExperienceGained(participant.getExperienceGained())
                    .setScore(participant.getScore())
                    .setMainChestsFound(participant.isHasMainChest() ? 1 : 0)
                    .setGameDurationSeconds(gameDurationSeconds)
                    .build();

            userStatsService.updateStatsAfterGame(participant.getUser().getId(), gameResult);

        } catch (Exception e) {
            log.error("Error updating user stats for user {}: {}", participant.getUser().getId(), e.getMessage());
        }
    }

    /**
     * Checks if a lobby should auto-start the game based on readiness of participants.
     *
     * @param lobbyId the lobby ID
     */
    private void checkAutoStartConditions(Long lobbyId) {
        Lobbies lobby = lobbiesRepository.findById(lobbyId).orElse(null);
        if (lobby == null || lobby.getStatus() != Lobbies.LobbyStatus.WAITING) return;

        long readyCount = lobbyParticipantsRepository.countByLobbyIdAndIsReady(lobbyId, true);
        long totalPlayers = lobby.getCurrentPlayerCount();

        if (readyCount >= 2 && readyCount == totalPlayers) {
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    startGameSession(lobby);
                }
            }, 5000);

            // Notify players about auto-start
            Map<String, Object> autoStartEvent = Map.of(
                    "type", "AUTO_START_COUNTDOWN",
                    "lobbyId", lobbyId,
                    "countdown", 5
            );

            messagingTemplate.convertAndSend(
                    "/topic/lobby/" + lobbyId + "/events", autoStartEvent);
        }
    }

    /**
     * Checks if the game should end based on the remaining players or game objectives.
     *
     * @param gameSessionId the game session ID
     */
    private void checkGameEndConditions(Long gameSessionId) {
        ActiveGameStatus gameState = activeGames.get(gameSessionId);
        if (gameState == null) return;

        if (gameState.isMainChestFound()) {
            Long winnerId = gameState.getMainChestFinder();
            endGame(gameSessionId, winnerId, "MAIN_CHEST");
            return;
        }

        List<GameParticipants> allParticipants = gameParticipantsRepository
                .findByGame_GameId(gameSessionId);
        List<GameParticipants> alivePlayers = allParticipants.stream()
                .filter(GameParticipants::isAlive)
                .toList();

        if (alivePlayers.size() <= 1) {
            Long winnerId = alivePlayers.isEmpty() ? null : alivePlayers.get(0).getUser().getId();
            endGame(gameSessionId, winnerId, "LAST_STANDING");
        }
    }

    /**
     * Checks for player interactions with nearby objects, chests, or other players.
     *
     * @param gameSessionId the game session ID
     * @param userId the player user ID
     * @param position the player position
     */
    private void checkPlayerInteractions(Long gameSessionId, Long userId, Position position) {
        // Check for nearby chests, monsters, items, etc.
        ActiveGameStatus gameState = activeGames.get(gameSessionId);
        if (gameState != null) {
            gameState.checkInteractions(userId, position);
        }
    }

    /**
     * Starts a timer for a game session, ending it after 5 minutes if not already concluded.
     *
     * @param gameId the game ID
     */
    private void startGameTimer(Long gameId) {
        // 5 minute game timer as of right now... talk to Cole?
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                Game game = gameRepository.findById(gameId).orElse(null);
                if (game != null && game.getStatus() == GameStatus.ACTIVE) {
                    List<GameParticipants> participants = gameParticipantsRepository
                            .findByGame_GameId(gameId);

                    Long winnerId = participants.stream()
                            .max(Comparator.comparingInt(GameParticipants::getScore))
                            .map(gp -> gp.getUser().getId())
                            .orElse(null);

                    endGame(gameId, winnerId, "TIME_UP");
                }
            }
        }, 5 * 60 * 1000); // 5 minutes
    }

    /**
     * Broadcasts the current state of a lobby to all subscribed clients.
     *
     * @param lobbyId the lobby ID
     */
    private void broadcastLobbyState(Long lobbyId) {
        Map<String, Object> state = createLobbyStateDTO(lobbyId);
        messagingTemplate.convertAndSend("/topic/lobby/" + lobbyId + "/state", state);
    }

    /**
     * Creates a DTO representation of the lobby state for broadcasting or subscriptions.
     *
     * @param lobbyId the lobby ID
     * @return a map containing lobby state details
     */
    private Map<String, Object> createLobbyStateDTO(Long lobbyId) {
        Lobbies lobby = lobbiesRepository.findById(lobbyId).orElse(null);
        if (lobby == null) return new HashMap<>();

        List<LobbyParticipants> participants = lobbyParticipantsRepository.findByLobbyId(lobbyId);
        List<Map<String, Object>> players = new ArrayList<>();

        for (LobbyParticipants p : participants) {
            Map<String, Object> player = new HashMap<>();
            player.put("userId", p.getUser().getId());
            player.put("username", p.getUser().getUsername());
            player.put("ready", p.isReady());
            player.put("isOwner", Objects.equals(lobby.getOwnerId(), p.getUser().getId()));
            players.add(player);
        }

        Map<String, Object> state = new HashMap<>();
        state.put("lobbyId", lobby.getId());
        state.put("lobbyCode", lobby.getLobbyCode());
        state.put("name", lobby.getName());
        state.put("status", lobby.getStatus());
        state.put("isPrivate", lobby.isPrivate());
        state.put("ownerId", lobby.getOwnerId());
        state.put("currentPlayerCount", lobby.getCurrentPlayerCount());
        state.put("maxPlayers", lobby.getMaxPlayers());
        state.put("players", players);
        state.put("canStart", participants.stream().allMatch(LobbyParticipants::isReady) && participants.size() >= 2);

        return state;
    }

    // === HELPER METHOD FOR TYPE-SAFE MAP CREATION === ... STC!! :)
    private Map<String, Object> createStringObjectMap(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    /**
     * Creates a DTO representation of the game state for broadcasting or subscriptions.
     *
     * @param gameSessionId the game session ID
     * @return a map containing game state details
     */
    private Map<String, Object> createGameStateDTO(Long gameSessionId) {
        ActiveGameStatus gameState = activeGames.get(gameSessionId);
        if (gameState == null) return Map.of();

        return gameState.getGameStateDTO();
    }

    /**
     * Creates a DTO for game results including placement, score, kills, deaths, and XP for all participants.
     *
     * @param gameSessionId the game session ID
     * @param participants the participants in the game
     * @param winCondition the condition under which the game ended
     * @return a map containing game results
     */
    private Map<String, Object> createGameResultsDTO(Long gameSessionId, List<GameParticipants> participants, String winCondition) {
        List<Map<String, Object>> results = new ArrayList<>();

        for (GameParticipants p : participants) {
            Map<String, Object> playerResult = new HashMap<>();
            playerResult.put("userId", p.getUser().getId());
            playerResult.put("username", p.getUser().getUsername());
            playerResult.put("placement", p.getPlacement());
            playerResult.put("score", p.getScore());
            playerResult.put("kills", p.getKills());
            playerResult.put("deaths", p.getDeaths());
            playerResult.put("experience", p.getExperienceGained());
            playerResult.put("alive", p.isAlive());
            results.add(playerResult);
        }

        results.sort(Comparator.comparingInt(r -> (Integer) r.get("placement")));

        Map<String, Object> response = new HashMap<>();
        response.put("type", "GAME_RESULTS");
        response.put("gameSessionId", gameSessionId);
        response.put("winCondition", winCondition);
        response.put("results", results);

        return response;
    }

    /**
     * Sends an error message to a specific user.
     *
     * @param userId the user ID
     * @param errorType the type of error
     * @param message the error message
     */
    private void sendError(Long userId, String errorType, String message) {
        Map<String, Object> error = Map.of(
                "type", "ERROR",
                "errorType", errorType,
                "message", message,
                "timestamp", System.currentTimeMillis()
        );

        messagingTemplate.convertAndSendToUser(userId.toString(), "/queue/errors", error);
    }

    // Handle item pickup/use/interaction (simplified)
    private void handleItemPickup(GameActionRequest request) {
        // FOR DEMO 4
    }

    private void handleItemUse(GameActionRequest request) {
        // FOR DEMO 4
    }

    private void handleInteraction(GameActionRequest request) {
        // FOR DEMO 4
    }
}