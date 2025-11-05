package com.mimicry.Lobbies;
import lombok.Data;
import java.util.Map;

/**
 * A collection of Data Transfer Objects (DTOs) used for lobby and game interactions.
 * AS OF THE MOST RECENT UPDATES AND IN SPLITTING THE WEBSOCKET THIS MAY BE SPLIT AS WELL BUT ALL WILL BE FUNCTIONAL
 *
 * Author: Anna Hlusak
 */
public interface LobbiesDTOs {
    /** -------------- LOBBY DTOS ------------------- **/

    /**
     * Represents a request for a user to join a lobby.
     */
    @Data
    public class LobbyJoinRequest {
        private Long userId;
        private int lobbyCode;
    }

    /**
     * Represents a request to toggle a user's ready status in a lobby.
     */
    @Data
    public class ReadyToggleRequest {
        private Long userId;
        private Long lobbyId;
        private boolean ready;
    }

    /**
     * Represents a request to start a game by a specific user in a lobby.
     */
    @Data
    public class StartGameRequest {
        private Long userId;
        private Long lobbyId;
    }

    /**
     * Represents a request to kick a player from a lobby.
     */
    @Data
    public class KickPlayerRequest {
        private Long requesterUserId;
        private Long targetUserId;
        private Long lobbyId;
    }

    /**
     * Represents a request for a user to select a character decal.
     */
    @Data
    public class CharacterSelectRequest {
        private Long userId;
        private Long lobbyId;
        private String characterDecal;
    }

    /** -------------- GAME DTOS ------------------- **/

    /**
     * Represents a player's movement update in the game.
     */
    @Data
    public class MovementRequest {
        private Long userId;
        private Long gameId;
        private Position position;
        private int direction;
    }

    /**
     * Represents a 2D position in the game world.
     */
    @Data
    public class Position {
        private float x;
        private float y;

        public Position(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Represents a request to perform an attack in the game.
     */
    @Data
    public class AttackRequest {
        private Long userId;
        private Long gameId;
        private String monsterId;
        private float range = 2f;
    }

    /**
     * Represents a request to open a chest in the game.
     */
    @Data
    public class ChestOpenRequest {
        private Long userId;
        private Long gameId;
        private String chestId;
    }

    /**
     * Represents a general action request in the game, such as picking up or using an item.
     */
    @Data
    public class GameActionRequest {
        private Long userId;
        private Long gameId;
        private String actionType; // "PICKUP_ITEM", "USE_ITEM", "INTERACT", ETC. | STILL WORKING ON THIS PART
        private Map<String, Object> data;
    }
}
