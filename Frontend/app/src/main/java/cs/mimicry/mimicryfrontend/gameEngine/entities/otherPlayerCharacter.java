package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;

/**
 * Class for the other players in the game
 */
public class otherPlayerCharacter extends Characters {

    private float targetX;
    private float targetY;
    private int targetDirection;
    private Long userId;

    /**
     * gathers userID information
     * @param pos
     * @param gameCharTypes
     * @param userId
     */
    public otherPlayerCharacter(PointF pos, GameCharacters gameCharTypes, Long userId) {
        super(pos, gameCharTypes);
        this.userId = userId;
        this.targetX = pos.x;
        this.targetY = pos.y;
        this.targetDirection = 0;
    }

    /**
     * Updates position from websocket data
     */
    public void updateFromNetwork(float x, float y, int direction) {
        this.targetX = x;
        this.targetY = y;
        this.targetDirection = direction;
        setFaceDir(direction);
    }

    /**
     * Set position directly (for teleporting/spawning)
     */
    public void setPosition(float x, float y) {
        this.targetX = x;
        this.targetY = y;
        // Update hitbox position if needed
        if (getHitbox() != null) {
            float offsetX = x - getHitbox().left;
            float offsetY = y - getHitbox().top;
            getHitbox().offset(offsetX, offsetY);
        }
    }

    /**
     * updates the players accordingly
     * @param delta
     */
    public void update(double delta) {
        // Interpolate towards target position for smooth movement
        smoothMove(delta);
        updateMove(delta);
        updateAnimation();
    }

    /**
     * Smooth interpolation to target position
     */
    private void smoothMove(double delta) {
        if (getHitbox() == null) return;

        float currentX = getHitbox().left;
        float currentY = getHitbox().top;

        float dx = targetX - currentX;
        float dy = targetY - currentY;

        // Interpolation factor (adjust for smoother/snappier movement)
        float lerpFactor = (float)(delta * 5.0); // Adjust multiplier as needed

        if (Math.abs(dx) > 0.5f || Math.abs(dy) > 0.5f) {
            float moveX = dx * lerpFactor;
            float moveY = dy * lerpFactor;
            getHitbox().offset(moveX, moveY);
        }
    }

    /**
     * Will become new reciever of the other players movement
     * @param delta
     */
    private void updateMove(double delta) {
        // Additional movement logic if needed
        // The network position updates are handled in smoothMove()
    }

    /**
     * Getter for the userID
     * @return
     */
    public Long getUserId() {
        return userId;
    }
}