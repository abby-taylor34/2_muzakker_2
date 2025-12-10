package cs.mimicry.mimicryfrontend.gameEngine.helpers;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;

/**
 * @author: Cole Flickinger
 * Date last Edited: 10/15/2025
 */
public final class GameConstants {


    /**
     * These just help us recognize what direction things are facing, so we don't have so many magic numbers
     */
    public static final class Face_dir{
        public static final int DOWN = 0;
        public static final int UP = 1;
        public static final int LEFT = 2;
        public static final int RIGHT = 3;
    }

    /**
     * Similar to what's above. We keep these here in order to make sure that there aren't imaginary numbers
     */
    public static final class Sprite{
        public static final int MAP_DEFAULT_SIZE = 64; //represents 16 pixel width, will need to update to 64 for actual testing
        public static final int CHARACTER_DEFAULT_SIZE = 16;
        public static final int MAP_SCALE_MULTIPLIER = 3;

        public static final int CHARACTER_SCALE_MULTIPLIER = 8;

        public static final int MAP_SIZE = MAP_DEFAULT_SIZE * MAP_SCALE_MULTIPLIER;

        public static final int CHARACTER_SIZE = CHARACTER_DEFAULT_SIZE * CHARACTER_SCALE_MULTIPLIER;

    }

    /**
     * Determines how fast the animations change and the number of animations in a row in the spritesheet per change
     */
    public static final class Animation{
        public static final int SPEED = 10; //6 animations per second from 60 / animationSpeed
        public static final int AMOUNT = 4; //This is for how many different character sprites there are per animation in the spritesheet
    }

    /**
     * Future implementation for the game character ID's, will need to be omit to it's own class eventually
     */
    public static class CurrentPlayer{
        public static int currentPlayerID = 0;
    }
}
