package cs.mimicry.mimicryfrontend.gameEngine.environments;

/**
 * @author: Cole Flickinger
 * Date last Editted: 10/22/2025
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

import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

/**
 * Map manager class which takes care of the rendering of the map's json object and parses in onto the map.
 */
public class MapManager {

    private int[][] spriteIds;
    private GameMap currentMap;

    private float cameraX, cameraY;

    private float playerCameraX, playerCameraY;

    private float player2PositionX, player2PositionY;

    private Context context;

    /**
     * Constructor for the map manager
     */
    public MapManager(Context context){
        this.context = context;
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
                int spriteId = currentMap.getSpriteId(j, i);
                Bitmap sprite = null;
                if (Floor.OUTSIDE != null){
                    sprite = Floor.OUTSIDE.getSprites(spriteId);
                }

                if (sprite != null && !sprite.isRecycled()){
                    c.drawBitmap(sprite, i * GameConstants.Sprite.MAP_SIZE + cameraX, j * GameConstants.Sprite.MAP_SIZE + cameraY, null);
                } else {
                    Log.e("MapManager", "Sprite missing or recycled for ID: " + spriteId);
                }
            }
        }
    }

    /**
     * Initializes the map via a 2D array, we will likely not be doing things this way in the actual game
     */
    private void initTestMap(){
        try {
            InputStream is = context.getAssets().open("mapCodes/final_single-layer_sabertooth.json");

            int size = is.available();
            byte[] buffer = new byte[size];

            is.read(buffer);
            is.close();

            String jsonStr = new String(buffer, "UTF-8");

            JSONObject json = new JSONObject(jsonStr);
            JSONArray layers = json.getJSONArray("layers");
            JSONObject firstLayer = layers.getJSONObject(0);
            JSONArray data = firstLayer.getJSONArray("data");

            spriteIds = new int[data.length()][];

            for (int i = 0; i < data.length(); i++){
                JSONArray row = data.getJSONArray(i);
                spriteIds[i] = new int[row.length()];
                for (int j = 0; j < row.length(); j++){
                    spriteIds[i][j] = row.getInt(j);
                }
            }

            currentMap = new GameMap(spriteIds);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
