package cs.mimicry.mimicryfrontend.gameEngine.entities;

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

import android.graphics.PointF;
import android.util.Log;

import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;
import cs.mimicry.mimicryfrontend.gameEngine.multiplayer.SendPlayerInfo;

/**
 * Super class of the current player, will need to update with websocket logic
 */
public class Player extends Characters {
    //We will send the info of the player's pos from the update method inside of here
    public Player(){ //add a playerID to send over, can be from the user parcelable

        //the PointF is where it's rendered on the screen, for the position, we likely need a new parameter for where on the gamemap we are.
        //here we gain the player's position and choose the character type
        super(new PointF(GAME_WIDTH/2, GAME_HEIGHT/2), GameCharacters.PLAYER);
        //x = 0 is left
        //y = 0 is up
    }

    //height in pixels = 512
    //height in pixels = 352
    //Player is at 248, 168

    /**
     * updates the players info
     * @param delta
     * @param movePlayer
     */
    public void update(double delta, boolean movePlayer){
        //Log.d("Checking movePlayer", "Is player moving: " + movePlayer);
        if(movePlayer){
            //Log.d("Checking player", "Is this functioning?");
            updateAnimation();
        }
    }
}
