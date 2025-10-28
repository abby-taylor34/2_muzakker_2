package com.mimicry.GameScoreEvents;

/**
 * Author: Anna Hlusak
 *
 * Documents the current means of accumulating points during a round, including
 * killing a monster, opening a chest, obtaining an artifact, and other bonuses
 * (i.e. longest alive, circumstantial... STC).
 */
public enum GameScoreType {
    KILL,
    CHEST,
    ARTIFACT,
    BONUS
}
