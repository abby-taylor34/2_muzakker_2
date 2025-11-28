package cs.mimicry.mimicryfrontend.gameEngine.environments;

/**
 * @author: Cole Flickinger
 * Date last Editted: 10/22/2025
 */

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

import android.graphics.Canvas;
import android.graphics.PointF;
import android.util.Log;

import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

/**
 * Map manager class which takes care of the rendering of the map's json object and parses in onto the map.
 */
public class MapManager {

    private GameMap currentMap;

    private float cameraX, cameraY;

    private float playerCameraX, playerCameraY;

    private float player2PositionX, player2PositionY;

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
        this.cameraX = cameraX + (GAME_WIDTH / 2);
        this.cameraY = cameraY + (GAME_HEIGHT / 2);
    }

    /**
     * getter for the player's map positions
     * @param playerCameraX
     * @param playerCameraY
     */
    public void setPlayerCameraValues(float playerCameraX, float playerCameraY){
        this.playerCameraX = playerCameraX;
        this.playerCameraY = playerCameraY;
    }

    /**
     * setter for the other players map postions,
     * looking to make dynamic soon tho
     * @param player2PositionX
     * @param player2PositionY
     */
    public void setPlayer2PositionValues(float player2PositionX, float player2PositionY){
        this.player2PositionX = player2PositionX + GAME_WIDTH + 200;
        this.player2PositionY = player2PositionY + GAME_HEIGHT + 200;
        //System.out.println(player2PositionX + ", " + player2PositionY);
    }

    /**
     * I think this was from a previous idea
     * @return
     */
    public PointF getPlayer2PositionValues(){
        setPlayer2PositionValues(player2PositionX, player2PositionY);
        PointF pos = new PointF(player2PositionX, player2PositionY);
        return pos;
    }

    /**
     * Getter for the cameraX
     * @return
     */
    public float getCameraX() {
        return cameraX;
    }

    /**
     * Getter for the cameraY
     * @return
     */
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
                c.drawBitmap(Floor.OUTSIDE.getSprites(currentMap.getSpriteId(j,i)), i * GameConstants.Sprite.SIZE + playerCameraX, j * GameConstants.Sprite.SIZE + playerCameraY, null);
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
}
