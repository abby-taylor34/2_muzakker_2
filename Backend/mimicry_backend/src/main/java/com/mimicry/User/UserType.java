package com.mimicry.User;

/**
 * @Author: Abby Taylor
 * @Date: 10/30/2025
 *
 * Creates a UserType instance for each User so they can be marked as a plain user, admin, or lobby admin
 * if they end up creating a lobby.
 */
public enum UserType {
    ADMIN,
    USER,
    LOBBY_ADMIN
}
