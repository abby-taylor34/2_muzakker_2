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
<<<<<<< HEAD
        public static final int MAP_DEFAULT_SIZE = 64; //represents 16 pixel width, will need to update to 64 for actual testing
        public static final int CHARACTER_DEFAULT_SIZE = 16;
        public static final int MAP_SCALE_MULTIPLIER = 3;

        public static final int CHARACTER_SCALE_MULTIPLIER = 8;

        public static final int MAP_SIZE = MAP_DEFAULT_SIZE * MAP_SCALE_MULTIPLIER;

        public static final int CHARACTER_SIZE = CHARACTER_DEFAULT_SIZE * CHARACTER_SCALE_MULTIPLIER;
=======
        //default size for the map tiles which are 64 x 64
        public static final int DEFAULT_SIZE = 64;
        //the current test sprites are 16 x 16, therefore the default character size is 16
        public static final int CHARACTER_DEFAULT_SIZE = 16;
        //since we might want to scale the map and character differently, like I needed for testing, each can be different
        public static final int MAP_SCALE_MULTIPLIER = 3;
        public static final int CHARACTER_SCALE_MULTIPLIER = 8;
        //same idea for sizes as the scalers
        public static final int MAP_SIZE = DEFAULT_SIZE * MAP_SCALE_MULTIPLIER;
        public static final int CHARACTER_SIZE = DEFAULT_SIZE * CHARACTER_SCALE_MULTIPLIER;
>>>>>>> main

    }

    public static final class Animation{
        public static final int SPEED = 10; //6 animations per second from 60 / animationSpeed
        public static final int AMOUNT = 4; //This is for how many different character sprites there are per animation in the spritesheet
    }

    public static class CurrentPlayer{
        public static int currentPlayerID = 0;
    }

    public static final class GameDimensions{
        public static final float ENDX = 512;
        public static final float ENDY = 352;
        public static final float STARTX = 0;
        public static final float STARTY = 0;
    }
}
