package cs.mimicry.mimicryfrontend.gameEngine.inputs;

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

public class Coordinates {
    public Coordinates(){
    }

    public float getCoordX(float cameraX){
        return cameraX - (GAME_WIDTH /2);
    }

    public float getCoordY(float cameraY){
        return cameraY - (GAME_HEIGHT /2);
    }
}
