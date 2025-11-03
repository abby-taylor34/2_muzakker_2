package cs.mimicry.mimicryfrontend.gameEngine.entities;

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

import android.graphics.PointF;
import android.util.Log;

public class Player extends Characters {
    //We will send the info of the player's pos from the update method inside of here
    public Player(){ //add a playerID to send over, can be from the user parcelable

        super(new PointF(GAME_WIDTH /2, GAME_HEIGHT / 2), GameCharacters.PLAYER); //here we gain the player's position and choose the character type

    }

    public void update(double delta, boolean movePlayer){
        //Log.d("Checking movePlayer", "Is player moving: " + movePlayer);
        if(movePlayer){
            //Log.d("Checking player", "Is this functioning?");
            updateAnimation();
        }
    }
}
