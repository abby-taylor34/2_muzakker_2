package cs.mimicry.mimicryfrontend.gameEngine.environments;

/**
 * @Author: Cole Flickinger
 * Date last Editted: 10/22/2025
 */

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

import android.graphics.Canvas;
import android.graphics.PointF;
import android.util.Log;

import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

public class MapManager {

    private GameMap currentMap;

    private float cameraX, cameraY;

    /**
     * Constructor for the map manager
     */
    public MapManager(){
        initTestMap();
    }

    /**
     * Setter for the camera values so we can render from the proper place
     * @param cameraX
     * @param cameraY
     */
    public void setCameraValues(float cameraX, float cameraY){
        this.cameraX = cameraX;
        this.cameraY = cameraY;
    }

    public float getCameraX() {
        return cameraX;
    }

    public float getCameraY() {
        return cameraY;
    }

    /**
     * Here we draw the map based off how we get the bitmaps from the Id's in spriteIDs and scale it accordingly
     * @param c
     */
    public void draw(Canvas c){
        for(int j = 0; j < currentMap.getArrayHeight(); j++){
            for(int i = 0; i < currentMap.getArrayWidth(); i++){
                //Log.d("height", "" + currentMap.getArrayWidth());
                c.drawBitmap(Floor.OUTSIDE.getSprites(currentMap.getSpriteId(j,i)), i * GameConstants.Sprite.SIZE + cameraX, j * GameConstants.Sprite.SIZE + cameraY, null);
            }
        }
    }

    /**
     * Initializes the map via a 2D array, we will likely not be doing things this way in the actual game
     */
    private void initTestMap(){
        int[][] spriteIds = {
                {454, 276, 275, 275, 190, 275, 275, 279, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 169, 232, 238, 275, 275, 275, 276, 275, 275, 297, 110, 22, 89, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 190, 276, 275, 275, 279, 275, 275, 275, 279, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 190, 279, 275, 275, 169, 233, 275, 275, 275, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 190, 276, 277, 275, 190, 279, 279, 279, 275, 297, 110, 22, 23, 88, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 235, 232, 232, 232, 260, 279, 276, 279, 275, 297, 110, 22, 23, 89, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 275, 275, 275, 275, 190, 279, 279, 279, 275, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 277, 275, 275, 279, 275, 257, 232, 232, 232, 238, 297, 110, 22, 88, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 190, 279, 275, 275, 169, 233, 275, 275, 275, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 190, 276, 277, 275, 190, 279, 279, 279, 275, 297, 110, 22, 23, 88, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 235, 232, 232, 232, 260, 279, 276, 279, 275, 297, 110, 22, 23, 89, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 275, 275, 275, 275, 190, 279, 279, 279, 275, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 277, 275, 275, 279, 275, 257, 232, 232, 232, 238, 297, 110, 22, 88, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 190, 279, 275, 275, 169, 233, 275, 275, 275, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 190, 276, 277, 275, 190, 279, 279, 279, 275, 297, 110, 22, 23, 88, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 235, 232, 232, 232, 260, 279, 276, 279, 275, 297, 110, 22, 23, 89, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 275, 275, 275, 275, 190, 279, 279, 279, 275, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 277, 275, 275, 279, 275, 257, 232, 232, 232, 238, 297, 110, 22, 88, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 275, 275, 275, 275, 190, 279, 275, 275, 275, 297, 110, 22, 23, 23, 88, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 275, 275, 275, 275, 275, 190, 279, 279, 279, 279, 297, 110, 22, 23, 23, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 169, 232, 232, 232, 232, 239, 232, 232, 232, 172, 297, 110, 22, 23, 89, 23, 24, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132},
                {454, 190, 279, 275, 275, 275, 275, 275, 275, 275, 190, 297, 110, 44, 45, 45, 45, 46, 110, 132, 275, 275, 275, 297, 110, 0, 1, 1, 1, 2, 110, 132}
        };

        //32 wide
        //22 tall


        currentMap = new GameMap(spriteIds);

    }

    public PointF getWorldMapSize(){
        PointF bottomRight = new PointF(currentMap.getArrayWidth() * GameConstants.Sprite.SIZE, currentMap.getArrayHeight() * GameConstants.Sprite.SIZE);
        return bottomRight;
    }

    public void setPlayerMapPosition(){

    }
    public PointF getPlayerMapSize(){
        PointF bottomRight = new PointF(GAME_WIDTH, GAME_HEIGHT);
        return bottomRight;
    }
}
