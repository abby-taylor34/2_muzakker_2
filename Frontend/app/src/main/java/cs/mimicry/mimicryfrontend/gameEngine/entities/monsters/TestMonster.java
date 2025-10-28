package cs.mimicry.mimicryfrontend.gameEngine.entities.monsters;

import android.graphics.PointF;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Characters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;

public class TestMonster extends Characters {
    public TestMonster(PointF pos, GameCharacters gameCharTypes){
        super(pos, gameCharTypes);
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
