package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;

public class Player extends Characters {
    //We will send the info of the player's pos from the update method inside of here
    public Player(PointF pos){
        super(pos, GameCharacters.PLAYER);
    }
}
