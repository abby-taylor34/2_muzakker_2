package cs.mimicry.mimicryfrontend.gameEngine.entities;

import android.graphics.PointF;
import android.graphics.RectF;
import cs.mimicry.mimicryfrontend.gameEngine.helpers.GameConstants;

public class otherPlayerCharacter extends Characters {

    // Attack state
    private boolean isAttacking = false;
    private long attackStartTime = 0;
    private static final long ATTACK_DURATION = 300; // ms (same as your attack animation)

    // HP tracking
    private int hp = 100;
    private int maxHp = 100;

    public otherPlayerCharacter(PointF pos, GameCharacters gameCharTypes){
        super(pos, GameCharacters.OTHER_PLAYER);
    }

    public void update(double delta){
        updateMove(delta);
        updateAnimation();
    }

    private void updateMove(double delta) {
        // Movement logic if needed
    }

    /**
     * Start an attack animation
     */
    public void startAttack() {
        isAttacking = true;
        attackStartTime = System.currentTimeMillis();
    }

    /**
     * Check if player is currently attacking
     * Automatically clears after ATTACK_DURATION
     */
    public boolean isCurrentlyAttacking() {
        if (!isAttacking) return false;

        long elapsed = System.currentTimeMillis() - attackStartTime;
        if (elapsed > ATTACK_DURATION) {
            isAttacking = false;
            return false;
        }
        return true;
    }

    /**
     * Get the weapon hitbox for this player (in world coordinates)
     */
    public RectF getWeaponHitbox() {
        PointF pos = getWeaponPosition();
        float width = getWeaponWidth();
        float height = getWeaponHeight();

        return new RectF(pos.x, pos.y, pos.x + width, pos.y + height);
    }

    /**
     * Calculate weapon position based on facing direction
     */
    private PointF getWeaponPosition() {
        float weaponHeight = Weapons.BIG_SWORD.getHeight();
        float weaponWidth = Weapons.BIG_SWORD.getWidth();

        return switch(faceDir) {
            case GameConstants.Face_dir.UP ->
                    new PointF(hitbox.left, hitbox.top - weaponHeight);

            case GameConstants.Face_dir.DOWN ->
                    new PointF(hitbox.left + 2.5f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER,
                            hitbox.bottom);

            case GameConstants.Face_dir.LEFT ->
                    new PointF(hitbox.left - weaponHeight,
                            hitbox.bottom - weaponWidth - 0.75f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER);

            case GameConstants.Face_dir.RIGHT ->
                    new PointF(hitbox.right,
                            hitbox.bottom - weaponWidth - 0.75f * GameConstants.Sprite.CHARACTER_SCALE_MULTIPLIER);

            default -> new PointF(hitbox.left, hitbox.top);
        };
    }

    /**
     * Get weapon width based on direction
     */
    private float getWeaponWidth() {
        return switch(faceDir) {
            case GameConstants.Face_dir.UP, GameConstants.Face_dir.DOWN ->
                    Weapons.BIG_SWORD.getHeight();
            case GameConstants.Face_dir.LEFT, GameConstants.Face_dir.RIGHT ->
                    Weapons.BIG_SWORD.getWidth();
            default -> Weapons.BIG_SWORD.getWidth();
        };
    }

    /**
     * Get weapon height based on direction
     */
    private float getWeaponHeight() {
        return switch(faceDir) {
            case GameConstants.Face_dir.LEFT, GameConstants.Face_dir.RIGHT ->
                    Weapons.BIG_SWORD.getHeight();
            case GameConstants.Face_dir.UP, GameConstants.Face_dir.DOWN ->
                    Weapons.BIG_SWORD.getWidth();
            default -> Weapons.BIG_SWORD.getHeight();
        };
    }

    /**
     * Get weapon rotation angle for rendering
     */
    public float getWeaponRotation() {
        return switch(faceDir) {
            case GameConstants.Face_dir.RIGHT -> 90;
            case GameConstants.Face_dir.DOWN -> 180;
            case GameConstants.Face_dir.LEFT -> 270;
            default -> 0; // UP
        };
    }

    /**
     * Get weapon draw offset for fine-tuning sprite position
     */
    public PointF getWeaponDrawOffset() {
        return switch(faceDir) {
            case GameConstants.Face_dir.UP -> new PointF(0, 0);
            case GameConstants.Face_dir.DOWN -> new PointF(0, 0);
            case GameConstants.Face_dir.LEFT ->
                    new PointF(Weapons.BIG_SWORD.getWidth()/2,
                            -1 * (Weapons.BIG_SWORD.getHeight() / 3));
            case GameConstants.Face_dir.RIGHT ->
                    new PointF(Weapons.BIG_SWORD.getWidth()/2,
                            -1 * (Weapons.BIG_SWORD.getHeight() / 3));
            default -> new PointF(0, 0);
        };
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

    /**
     * Get current HP
     */
    public int getHp() {
        return hp;
    }

    /**
     * Set HP
     */
    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(hp, maxHp));
    }

    /**
     * Take damage
     */
    public void takeDamage(int damage) {
        this.hp = Math.max(0, hp - damage);
    }

    /**
     * Check if alive
     */
    public boolean isAlive() {
        return hp > 0;
    }
}