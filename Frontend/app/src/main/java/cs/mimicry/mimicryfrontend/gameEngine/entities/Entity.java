package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;

/**
 * Main super class of any non-tile object.
 * Contains hitbox and that's it
 */
public abstract class Entity {
    protected RectF hitbox;

    /**
     * constructor of the Entity class
     * @param pos
     * @param width
     * @param height
     */
    public Entity(PointF pos, float width, float height){
        this.hitbox = new RectF(pos.x, pos.y, pos.x + width, pos.y + height);
    }

    /**
     * Getter for the hitbox, used often for drawing and collision
     * @return
     */
    public RectF getHitbox() {
        return hitbox;
    }


}
