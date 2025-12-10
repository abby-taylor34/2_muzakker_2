package cs.mimicry.mimicryfrontend.gameEngine.helpers;

import android.service.quicksettings.Tile;

import cs.mimicry.mimicryfrontend.gameEngine.environments.Floor;
import cs.mimicry.mimicryfrontend.gameEngine.environments.GameMap;

public class HelpMethods {

    public static boolean canWalkHere(float x, float y, GameMap gameMap){
        /*
        check top bottom, left right bounds
         */
        if (x < 0 || y < 0){
            return false;
        }
        if (x >= gameMap.getMapWidth() || y >= gameMap.getMapHeight()){
            return false;
        }
        /*
        get the tile position
         */
        int tileX = (int) (x / GameConstants.Sprite.MAP_DEFAULT_SIZE);
        int tileY = (int) (y / GameConstants.Sprite.MAP_DEFAULT_SIZE);
        //use the position to get the tileId
        int tileId = gameMap.getSpriteId(tileX, tileY);
        //return if it is walkable or not
        return isTileWalkable(tileId);
    }

    public static boolean isTileWalkable(int tileId){
        return (tileId == 15 || tileId == 16);
    }
}
