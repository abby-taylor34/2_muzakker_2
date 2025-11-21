package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Characters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;

public class otherPlayerCharacter extends Characters {
    public otherPlayerCharacter(PointF pos, GameCharacters gameCharTypes){
        super(pos, gameCharTypes);
        System.out.println(pos.x + ", " + pos.y);
    }

    public void update(double delta){ //Same idea as the players delta speed
        updateMove(delta);
        updateAnimation();
    }

    private void updateMove(double delta) {
        //Will code eventually
        /*
        Current ideas is to have the skeleton object have it's own distinct faceDir
         */
    }

}
