package cs.mimicry.mimicryfrontend.gameEngine.environments;

/**
 * @Author: Cole Flickinger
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

import cs.mimicry.mimicryfrontend.gameEngine.GameActivity;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

public class MapManager {

    private int[][] spriteIds;
    private GameMap currentMap;

    private float cameraX, cameraY;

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
    public void draw(Canvas c) {
        if (currentMap == null) return; // safety check

        for (int j = 0; j < currentMap.getArrayHeight(); j++) {
            for (int i = 0; i < currentMap.getArrayWidth(); i++) {
                int spriteId = currentMap.getSpriteId(j, i);
                Bitmap sprite = null;
                if (Floor.OUTSIDE != null) {
                    sprite = Floor.OUTSIDE.getSprites(spriteId);
                }

                if (sprite != null && !sprite.isRecycled()) {
                    c.drawBitmap(sprite, i * GameConstants.Sprite.SIZE + cameraX,
                            j * GameConstants.Sprite.SIZE + cameraY, null);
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
     */
    private void initTestMap(){
        try{
            Log.d("MapManager", "Loading JSON...");
            InputStream is = context.getAssets().open("mapCodes/single-layer_sg_map.json");
            Log.d("MapManager", "JSON loaded, size: " + is.available());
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
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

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
