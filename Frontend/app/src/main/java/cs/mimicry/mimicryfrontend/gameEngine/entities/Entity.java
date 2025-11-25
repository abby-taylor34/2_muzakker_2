package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;
import android.graphics.RectF;
import android.util.Log;

public abstract class Entity {
    protected RectF hitbox;

    public Entity(PointF pos, float width, float height){
        this.hitbox = new RectF(pos.x, pos.y, pos.x + width, pos.y + height);
    }

    public RectF getHitbox() {
        return hitbox;
    }


}
