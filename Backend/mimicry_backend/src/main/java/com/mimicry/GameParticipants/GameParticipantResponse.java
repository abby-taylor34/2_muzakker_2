package com.mimicry.GameParticipants;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.format.DateTimeFormatter;

/**
 * DTO representing per-player data within a Game.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameParticipantResponse {

    private Long id;
    private Long userId;
    private String username;
    private int finalXp;
    private Integer finalPosition;
    private Integer survivalTimeSeconds;
    private int monstersKilled;
    private int chestsOpened;
    private boolean mainChestOpened;
    private String joinedAt;
    private String leftAt;
    private String completionStatus;

    // Static factory method
    public static GameParticipantResponse fromEntity(GameParticipants gp) {
        GameParticipantResponse dto = new GameParticipantResponse();

        dto.id = gp.getId();
        dto.userId = gp.getUser().getId();
        dto.username = gp.getUser().getUsername();
        dto.finalXp = gp.getFinalXp();
        dto.finalPosition = gp.getFinalPosition();
        dto.survivalTimeSeconds = gp.getSurvivalTimeSeconds();
        dto.monstersKilled = gp.getMonstersKilled();
        dto.chestsOpened = gp.getChestsOpened();
        dto.mainChestOpened = gp.isMainChestOpened();
        dto.completionStatus = gp.getCompletionStatus().name();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        dto.joinedAt = gp.getJoinedAt() != null ? gp.getJoinedAt().format(fmt) : null;
        dto.leftAt = gp.getLeftAt() != null ? gp.getLeftAt().format(fmt) : null;

        return dto;
    }

    // Getters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public int getFinalXp() { return finalXp; }
    public Integer getFinalPosition() { return finalPosition; }
    public Integer getSurvivalTimeSeconds() { return survivalTimeSeconds; }
    public int getMonstersKilled() { return monstersKilled; }
    public int getChestsOpened() { return chestsOpened; }
    public boolean isMainChestOpened() { return mainChestOpened; }
    public String getJoinedAt() { return joinedAt; }
    public String getLeftAt() { return leftAt; }
    public String getCompletionStatus() { return completionStatus; }
}


