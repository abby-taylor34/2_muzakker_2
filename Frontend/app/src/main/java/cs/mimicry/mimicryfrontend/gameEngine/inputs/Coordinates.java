package cs.mimicry.mimicryfrontend.gameEngine.inputs;

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

/**
 * Small class that effectively is only a PointF for now. Will eventually hold on event logic and possible spawn point reciever for players and monster
 */
public class Coordinates {

    /**
     * Object for the Coordinates
     */
    public Coordinates(){
    }

    /**
     * Getter for the x coord
     * @param cameraX
     * @return
     */
    public float getCoordX(float cameraX){
        return cameraX - (GAME_WIDTH /2);
    }

    /**
     * Getter for the y coord
     * @param cameraY
     * @return
     */
    public float getCoordY(float cameraY){
        return cameraY - (GAME_HEIGHT /2);
    }
}
