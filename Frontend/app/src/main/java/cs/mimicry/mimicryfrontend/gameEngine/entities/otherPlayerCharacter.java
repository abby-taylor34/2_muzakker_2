// ============================================
// Updated otherPlayerCharacter.java
// ============================================
package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;
import android.graphics.RectF;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

public class otherPlayerCharacter extends Characters {

    public otherPlayerCharacter(PointF pos, GameCharacters gameCharTypes){
        super(pos, GameCharacters.OTHER_PLAYER);
    }

    public void update(double delta){
        updateMove(delta);
        updateAnimation();
    }

    private void updateMove(double delta) {
        // Will code eventually
    }

    /**
     * Updates position and hitbox together to maintain consistency
     */
    public void setPosition(float x, float y) {
        float width = hitbox.width();
        float height = hitbox.height();
        hitbox.set(x, y, x + width, y + height);
    }

    /**
     * Updates position using PointF
     */
    public void setPosition(PointF pos) {
        setPosition(pos.x, pos.y);
    }

    /**
     * Get the world-space hitbox (without camera offset)
     */
    public RectF getWorldHitbox() {
        return new RectF(hitbox);
    }

    /**
     * Get the screen-space hitbox (with camera offset applied)
     */
    public RectF getScreenHitbox(float cameraX, float cameraY) {
        return new RectF(
                hitbox.left + cameraX,
                hitbox.top + cameraY,
                hitbox.right + cameraX,
                hitbox.bottom + cameraY
        );
    }

    /**
     * Get position X
     */
    public float getPosX() {
        return hitbox.left;
    }

    /**
     * Get position Y
     */
    public float getPosY() {
        return hitbox.top;
    }
}