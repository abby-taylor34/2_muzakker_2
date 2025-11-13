
package cs.mimicry.mimicryfrontend.gameEngine.inputs;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

/**
 * This class will ideally be just an easier way to determine the coordinates of SET things,
 * updating an object like this for player movement might be difficult.
 */
public class Coordinates {
    private float x;
    private float y;
    public Coordinates(float x, float y){
        this.x = x;
        this.y = y;
    }
    public float getCoordX(){
        return x;
    }
    public float getCoordY(){
        return y;
    }

    public void setCoordX(float x){
        this.x = x;
    }

    public void setCoordY(float cameraY){
        this.y = cameraY;
    }
}
