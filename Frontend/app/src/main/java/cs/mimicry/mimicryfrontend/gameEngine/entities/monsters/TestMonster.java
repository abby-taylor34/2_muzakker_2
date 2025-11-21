package cs.mimicry.mimicryfrontend.gameEngine.entities.monsters;

import android.graphics.PointF;

import cs.mimicry.mimicryfrontend.gameEngine.entities.Characters;
import cs.mimicry.mimicryfrontend.gameEngine.entities.GameCharacters;

/**
 * Just a tester of implementation of the monster class
 */
public class TestMonster extends Characters {

    /**
     * Constructor of the TestMonster
     * @param pos
     * @param gameCharTypes
     */
    public TestMonster(PointF pos, GameCharacters gameCharTypes){
        super(pos, gameCharTypes);
    }

    /**
     * Update of the detla
     * @param delta
     */
    public void update(double delta){ //Same idea as the players delta speed
        updateMove(delta);
        updateAnimation();
    }

    /**
     * Eventual implementation of updateMove
     * @param delta
     */
    private void updateMove(double delta) {
        //Will code eventually
        /*
        Current ideas is to have the skeleton object have it's own distinct faceDir
         */
    }

}
