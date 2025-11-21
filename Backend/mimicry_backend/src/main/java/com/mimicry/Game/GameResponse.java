package com.mimicry.Game;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mimicry.GameParticipants.GameParticipantResponse;
import com.mimicry.User.User;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO representing a simplified view of a Game for REST responses.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameResponse {

    private Long gameId;
    private String startTime;
    private String endTime;
    private String status;
    private Long winnerId;
    private Long lobbyId;
    private Integer durationSeconds;
    private List<GameParticipantResponse> participants;

    public static GameResponse fromEntity(Game game) {
        GameResponse dto = new GameResponse();

        dto.gameId = game.getGameId();
        dto.status = game.getStatus().name();
        dto.winnerId = game.getWinner() != null ? game.getWinner().getId() : null;
        dto.lobbyId = game.getLobbyId().getId();
        dto.durationSeconds = game.getDurationSeconds();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        dto.startTime = game.getStartTime() != null ? game.getStartTime().format(fmt) : null;
        dto.endTime = game.getEndTime() != null ? game.getEndTime().format(fmt) : null;

        // map each participant to GameParticipantResponse
        dto.participants = game.getParticipants() != null
                ? game.getParticipants().stream()
                .map(GameParticipantResponse::fromEntity)
                .collect(Collectors.toList())
                : null;

        return dto;
    }

    // Getters
    public Long getGameId() { return gameId; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getStatus() { return status; }
    public Long getLobbyId() { return lobbyId; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public List<GameParticipantResponse> getParticipants() { return participants; }
}

