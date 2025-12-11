package cs.mimicry.mimicryfrontend.gameEngine.environments;

/**
 * @Author: Cole Flickinger
 * Date last Editted: 10/22/2025
 *
 * Secondary Author: Abby Taylor
 * Date last Edited: 11/03/2025
 * I made sure the stone golem map could be implemented correctly, figured out structure for the JSON
 * parsing via our Tiled objects, and made some organization efforts.
 */

import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_HEIGHT;
import static cs.mimicry.mimicryfrontend.gameEngine.GameActivity.GAME_WIDTH;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PointF;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;

import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.entities.Player;
import cs.mimicry.mimicryfrontend.gameEngine.entities.otherPlayerCharacter;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;
import cs.mimicry.mimicryfrontend.gameEngine.inputs.Coordinates;

public class MapManager {

    private int[][] spriteIds;
    private GameMap currentMap;

    private float cameraX, cameraY;
    private float playerCameraX, playerCameraY;
    private float otherPlayerCameraX, otherPlayerCameraY;

    private Context context;
    private int randomMapId; //should be between 1-4

    /**
     * Constructor for the map manager
     */
    public MapManager(Context context){
        this.context = context;
        /**
         * Randomize the number and assign it to randomMapId (1-4)
         * Use the Maps repository function (from Backend, if that is applicable, or something
         * like it) to take that random id and fetch the mapId from it.
         * Input the mapId into initTestMap().
         */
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

    public void setPlayerCameraValues(float playerCameraX, float playerCameraY){
        this.playerCameraX = playerCameraX + cameraX;
        this.playerCameraY = playerCameraY + cameraY;
    }

    public void setOtherPlayerPositionValues(float otherPlayerCameraX, float otherPlayerCameraY){
        this.otherPlayerCameraX = otherPlayerCameraX;
        this.otherPlayerCameraY = otherPlayerCameraY;
        //System.out.println("Player2 X: " + otherPlayerCameraX);
        //System.out.println("Player 2 Y: " + otherPlayerCameraY);
    }

    public boolean canMoveHere(float x, float y){
        if (x < 0 || y < 0){
            return false;
        }
        if (x >= getMaxWidthCurrentMap() || y >= getMaxHeightCurrentMap()){
            return false;
        }
        return true;
    }

    /*
    We need to times the maxWidth getting by the map scale multiplier otherwise it will be very off, if using a scale
    multiplier that is. In this case, it is three.
     */
    public int getMaxWidthCurrentMap(){
        return currentMap.getArrayWidth() * GameConstants.Sprite.MAP_DEFAULT_SIZE * GameConstants.Sprite.MAP_SCALE_MULTIPLIER;
    }

    public int getMaxHeightCurrentMap(){
        return currentMap.getArrayHeight() * GameConstants.Sprite.MAP_DEFAULT_SIZE * GameConstants.Sprite.MAP_SCALE_MULTIPLIER;
    }

    public float getCameraX() {
        return cameraX;
    }

    public float getCameraY() {
        return cameraY;
    }

    /**
     * Here we draw the map based off how we get the bitmaps from the Id's in spriteIDs and scale it accordingly
     *
     * STAYS SAME FOR RANDOMIZED MAP IMPLEMENT
     * @param c
     */
    public void draw(Canvas c) {
        if (currentMap == null) return; //safety check

        /*
        This function was edited so we aren't relying on hard coding, leaving room for
        necessary checks and inputs. We make sure the Floor object exists and if it does, intialize
        the sprite. Then proceed with drawing the Bitmap once the sprite is intialized and set up.
         */
        for (int j = 0; j < currentMap.getArrayHeight(); j++) {
            for (int i = 0; i < currentMap.getArrayWidth(); i++) {
                int spriteId = currentMap.getSpriteId(j, i);
                Bitmap sprite = null;
                if (Floor.OUTSIDE != null) {
                    /**
                     * Would there be a way to input the mapId into the Floor function, or a helper function
                     * to be sure we are deriving the correct Floor object?
                     */
                    sprite = Floor.OUTSIDE.getSprites(spriteId);
                }

                if (sprite != null && !sprite.isRecycled()) {
                    c.drawBitmap(sprite, i * GameConstants.Sprite.MAP_SIZE + playerCameraX,
                            j * GameConstants.Sprite.MAP_SIZE + playerCameraY, null);
                } else {
                    Log.e("MapManager", "Sprite missing or recycled for ID: " + spriteId);
                }
            }
        }
    }

    /**
     * Initializes the map via a 2D array, we will likely not be doing things this way in the actual game
     *
     * This is currently the stone golem map as a single layer
     *
     * The JSON that the map came from is structered as so:
     * "layers": {
     *     "data": [ [..,..,..]],
     *     ...
     * }
     */
    private void initTestMap(){ //make a parameter for the mapId and then do the conditions and process as follows
        try{
            //convert the asset folder in main and find the file for the single layer JSON
            /**
             * BEFORE DOING THE BUFFER AND SIZE
             * if (mapId == "SGM") {
             * InputStream is = context.getAssests().open("mapCodes/final_single-layer_sg.json");
             * }
             * if (mapId == "SBM") {
             * InputStream is = context.getAssests().open("mapCodes/final_single-layer_sabertooth.json");
             * }
             * if (mapId == "WPCM") {
             * InputStream is = context.getAssests().open("mapCodes/final_waypoint_map.json");
             * }
             * if (mapId = "MRM"){
             * InputStream is = context.getAssests().open("mapCodes/snow_frog_single-layer.json");
             * }
             *
             * EVERYTHING ELSE CAN STAY THE SAME SINCE SIZES OF MAPS ARE READ WITHIN PROGRAMS
             */
            InputStream is = context.getAssets().open("mapCodes/final_single-layer_sabertooth.json");
            //find all the necessary contents and read them/close the file
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            //create a new JSON string for the object
            String jsonStr = new String(buffer, "UTF-8");

            /*
            For the JSON, create a new JSONObject from the string derived via the file.
            The general structure for the JSON is outlined at the top of this function but we must enter
            through the first part "layers" and find the first index which is "data" AKA the array needed
             */
            JSONObject json = new JSONObject(jsonStr);
            JSONArray layers = json.getJSONArray("layers");
            JSONObject firstLayer = layers.getJSONObject(0);
            JSONArray data = firstLayer.getJSONArray("data");

            //make a new spriteIds 2D array
            spriteIds = new int[data.length()][];
            //input all rows and columns
            for (int i = 0; i < data.length(); i++){
                JSONArray row = data.getJSONArray(i);
                spriteIds[i] = new int[row.length()];
                for (int j = 0; j < row.length(); j++){
                    spriteIds[i][j] = row.getInt(j);
                }
            }
            //initialize currentMap with the given sprites
            currentMap = new GameMap(spriteIds);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public PointF getWorldMapSize(){
        return new PointF(currentMap.getArrayWidth() * GameConstants.Sprite.MAP_SIZE, currentMap.getArrayHeight() * GameConstants.Sprite.MAP_SIZE);
    }

    /**
     * Sets the players spawn coordinates
     * @param spawnCoords
     * @return
     */
    public Coordinates[] setPlayerMapPosition(Coordinates[] spawnCoords){
        System.out.println("world map width " + getWorldMapSize().x);
        System.out.println("world map height " + getWorldMapSize().y);
        //float padding = GameConstants.Sprite.CHARACTER_DEFAULT_SIZE * 2;

        //Should set player position in the bottom right(?)
        spawnCoords[0]  = new Coordinates(getWorldMapSize().x - (GAME_WIDTH) , getWorldMapSize().y - (GAME_HEIGHT));

        //Should set player in the bottom left
        spawnCoords[1] = new Coordinates((GAME_WIDTH/2), getWorldMapSize().y -  GAME_HEIGHT);

        //Should set player position in the top left
        spawnCoords[2] = new Coordinates(GAME_WIDTH,  GAME_HEIGHT);

        //Should set player position in the top right
        spawnCoords[3] = new Coordinates(getWorldMapSize().x - GAME_WIDTH,  GAME_HEIGHT);

        return spawnCoords;
    }
    public PointF getPlayerMapSize(){
        return new PointF(GAME_WIDTH, GAME_HEIGHT);
    }

    public GameMap getCurrentMap(){
        return currentMap;
    }

    /**
     * The proper call for this function is HelloWorld("System.out.println");
     * @param hehehaha
     */
    public void HelloWorld(String hehehaha){
        try{
            if(hehehaha.equals("System.out.println")){
                System.out.println("Hello World");
            }
        } catch (Error error) {
            System.out.println("WRONG SYNTAX");
        }
    }
}
