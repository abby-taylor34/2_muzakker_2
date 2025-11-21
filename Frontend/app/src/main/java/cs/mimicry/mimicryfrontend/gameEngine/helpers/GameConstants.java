package cs.mimicry.mimicryfrontend.gameEngine.helpers;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;

/**
 * @Author: Cole Flickinger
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
        public static final int DEFAULT_SIZE = 16; //represents 16 pixel width, will need to update to 64 for actual testing
        public static final int SCALE_MULTIPLIER = 6; //Multiplying the scale updwards because 16 pixels is very small on modern phones
        public static final int SIZE = DEFAULT_SIZE * SCALE_MULTIPLIER; //Just the total size of something on the game panel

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
