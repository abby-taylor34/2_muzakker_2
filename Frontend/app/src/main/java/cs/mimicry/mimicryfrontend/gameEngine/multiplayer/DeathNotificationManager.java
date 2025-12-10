package cs.mimicry.mimicryfrontend.gameEngine.multiplayer;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manages death notifications, kill feeds, and respawn timers
 */
public class DeathNotificationManager {

    // Kill feed notifications (top right corner)
    private List<KillFeedEntry> killFeed = new ArrayList<>();
    private static final int MAX_KILL_FEED_ENTRIES = 5;
    private static final long KILL_FEED_DURATION = 5000; // 5 seconds

    // Center screen notifications (YOU DIED, ELIMINATED!, etc.)
    private CenterNotification centerNotification = null;

    // Death screen overlay
    private DeathScreen deathScreen = null;

    // Paints
    private Paint killFeedPaint;
    private Paint killFeedBackgroundPaint;
    private Paint centerTextPaint;
    private Paint deathOverlayPaint;
    private Paint respawnTimerPaint;

    private int screenWidth;
    private int screenHeight;

    public DeathNotificationManager(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        initializePaints();
    }

    private void initializePaints() {
        // Kill feed text
        killFeedPaint = new Paint();
        killFeedPaint.setColor(Color.WHITE);
        killFeedPaint.setTextSize(32);
        killFeedPaint.setAntiAlias(true);
        killFeedPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        // Kill feed background
        killFeedBackgroundPaint = new Paint();
        killFeedBackgroundPaint.setColor(Color.argb(180, 0, 0, 0));
        killFeedBackgroundPaint.setStyle(Paint.Style.FILL);

        // Center notification text
        centerTextPaint = new Paint();
        centerTextPaint.setColor(Color.RED);
        centerTextPaint.setTextSize(120);
        centerTextPaint.setAntiAlias(true);
        centerTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        centerTextPaint.setTextAlign(Paint.Align.CENTER);

        // Death overlay
        deathOverlayPaint = new Paint();
        deathOverlayPaint.setColor(Color.argb(150, 0, 0, 0));
        deathOverlayPaint.setStyle(Paint.Style.FILL);

        // Respawn timer
        respawnTimerPaint = new Paint();
        respawnTimerPaint.setColor(Color.WHITE);
        respawnTimerPaint.setTextSize(48);
        respawnTimerPaint.setAntiAlias(true);
        respawnTimerPaint.setTextAlign(Paint.Align.CENTER);
    }

    // ========================================================================
    // PUBLIC API
    // ========================================================================

    /**
     * Show "YOU DIED" screen
     */
    public void showYouDied(String killerName) {
        centerNotification = new CenterNotification("YOU DIED", Color.RED, 2000);
        deathScreen = new DeathScreen(killerName);
    }

    /**
     * Show "ELIMINATED!" notification
     */
    public void showKillNotification(String victimName, int xpGained) {
        centerNotification = new CenterNotification("ELIMINATED!", Color.argb(255, 255, 215, 0), 2000);
        // Also add XP notification
        addKillFeedEntry("+" + xpGained + " XP", Color.argb(255, 255, 215, 0));
    }

    /**
     * Add entry to kill feed (top right)
     */
    public void addKillFeedEntry(String attackerName, String victimName) {
        killFeed.add(0, new KillFeedEntry(attackerName + " eliminated " + victimName));

        // Remove old entries
        if (killFeed.size() > MAX_KILL_FEED_ENTRIES) {
            killFeed.remove(killFeed.size() - 1);
        }
    }

    /**
     * Add simple kill feed message
     */
    public void addKillFeedEntry(String message, int color) {
        killFeed.add(0, new KillFeedEntry(message, color));

        if (killFeed.size() > MAX_KILL_FEED_ENTRIES) {
            killFeed.remove(killFeed.size() - 1);
        }
    }

    /**
     * Clear death screen (when player respawns)
     */
    public void clearDeathScreen() {
        deathScreen = null;
    }

    /**
     * Check if player is currently viewing death screen
     */
    public boolean isShowingDeathScreen() {
        return deathScreen != null;
    }

    /**
     * Check if countdown has finished
     */
    public boolean shouldReturnToLobby() {
        return deathScreen != null && deathScreen.returnSeconds <= 0;
    }

    // ========================================================================
    // UPDATE & DRAW
    // ========================================================================

    public void update(double delta) {
        // Update kill feed entries
        Iterator<KillFeedEntry> iterator = killFeed.iterator();
        while (iterator.hasNext()) {
            KillFeedEntry entry = iterator.next();
            entry.update();
            if (entry.isExpired()) {
                iterator.remove();
            }
        }

        // Update center notification
        if (centerNotification != null) {
            centerNotification.update();
            if (centerNotification.isExpired()) {
                centerNotification = null;
            }
        }

        // Update death screen
        if (deathScreen != null) {
            deathScreen.update();
        }
    }

    public void draw(Canvas canvas) {
        // Draw death screen overlay (if dead)
        if (deathScreen != null) {
            drawDeathScreen(canvas);
        }

        // Draw center notification
        if (centerNotification != null) {
            drawCenterNotification(canvas);
        }

        // Draw kill feed
        drawKillFeed(canvas);
    }

    private void drawKillFeed(Canvas canvas) {
        float x = screenWidth - 20; // Right edge
        float y = 50; // Top of screen

        for (KillFeedEntry entry : killFeed) {
            // Calculate alpha based on age
            int alpha = (int)(255 * entry.getAlphaRatio());

            // Measure text
            float textWidth = killFeedPaint.measureText(entry.message);
            float padding = 15;

            // Draw background box
            Paint bgPaint = new Paint(killFeedBackgroundPaint);
            bgPaint.setAlpha(alpha);
            canvas.drawRect(
                    x - textWidth - padding * 2,
                    y - 35,
                    x,
                    y + 10,
                    bgPaint
            );

            // Draw text
            Paint textPaint = new Paint(killFeedPaint);
            textPaint.setColor(entry.color);
            textPaint.setAlpha(alpha);
            textPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(entry.message, x - padding, y, textPaint);

            y += 55; // Move down for next entry
        }
    }

    private void drawCenterNotification(Canvas canvas) {
        float centerX = screenWidth / 2f;
        float centerY = screenHeight / 2f - 100;

        // Calculate alpha for fade effect
        int alpha = (int)(255 * centerNotification.getAlphaRatio());

        // Draw text with shadow for emphasis
        Paint shadowPaint = new Paint(centerTextPaint);
        shadowPaint.setColor(Color.BLACK);
        shadowPaint.setAlpha(alpha);
        canvas.drawText(centerNotification.message, centerX + 4, centerY + 4, shadowPaint);

        Paint mainPaint = new Paint(centerTextPaint);
        mainPaint.setColor(centerNotification.color);
        mainPaint.setAlpha(alpha);
        canvas.drawText(centerNotification.message, centerX, centerY, mainPaint);
    }

    private void drawDeathScreen(Canvas canvas) {
        // Draw dark overlay
        canvas.drawRect(0, 0, screenWidth, screenHeight, deathOverlayPaint);

        float centerX = screenWidth / 2f;
        float centerY = screenHeight / 2f;

        // Draw "Killed by [name]"
        Paint killedByPaint = new Paint(respawnTimerPaint);
        killedByPaint.setTextSize(40);
        canvas.drawText("Killed by: " + deathScreen.killerName,
                centerX, centerY - 100, killedByPaint);

        // Draw return to lobby message
        Paint returnPaint = new Paint(respawnTimerPaint);
        returnPaint.setTextSize(36);
        returnPaint.setColor(Color.LTGRAY);
        canvas.drawText("Returning to lobby...",
                centerX, centerY + 50, returnPaint);

        // Draw countdown
        if (deathScreen.returnSeconds > 0) {
            Paint countdownPaint = new Paint(respawnTimerPaint);
            countdownPaint.setTextSize(60);
            countdownPaint.setColor(Color.WHITE);
            canvas.drawText(String.valueOf(deathScreen.returnSeconds),
                    centerX, centerY + 150, countdownPaint);
        }
    }

    // ========================================================================
    // INNER CLASSES
    // ========================================================================

    private static class KillFeedEntry {
        String message;
        int color;
        long createTime;

        KillFeedEntry(String message) {
            this(message, Color.WHITE);
        }

        KillFeedEntry(String message, int color) {
            this.message = message;
            this.color = color;
            this.createTime = System.currentTimeMillis();
        }

        void update() {
            // Nothing to do
        }

        boolean isExpired() {
            return System.currentTimeMillis() - createTime > KILL_FEED_DURATION;
        }

        float getAlphaRatio() {
            long elapsed = System.currentTimeMillis() - createTime;
            if (elapsed > KILL_FEED_DURATION - 1000) {
                // Fade out in last second
                return 1.0f - ((elapsed - (KILL_FEED_DURATION - 1000)) / 1000f);
            }
            return 1.0f;
        }
    }

    private static class CenterNotification {
        String message;
        int color;
        long createTime;
        long duration;

        CenterNotification(String message, int color, long duration) {
            this.message = message;
            this.color = color;
            this.duration = duration;
            this.createTime = System.currentTimeMillis();
        }

        void update() {
            // Nothing to do
        }

        boolean isExpired() {
            return System.currentTimeMillis() - createTime > duration;
        }

        float getAlphaRatio() {
            long elapsed = System.currentTimeMillis() - createTime;

            // Fade in first 200ms
            if (elapsed < 200) {
                return elapsed / 200f;
            }

            // Fade out last 500ms
            if (elapsed > duration - 500) {
                return 1.0f - ((elapsed - (duration - 500)) / 500f);
            }

            return 1.0f;
        }
    }

    private static class DeathScreen {
        String killerName;
        int returnSeconds;
        long createTime;
        long lastSecondUpdate;

        DeathScreen(String killerName) {
            this.killerName = killerName;
            this.returnSeconds = 5; // 5 second countdown
            this.createTime = System.currentTimeMillis();
            this.lastSecondUpdate = createTime;
        }

        void update() {
            long now = System.currentTimeMillis();

            // Update countdown every second
            if (now - lastSecondUpdate >= 1000 && returnSeconds > 0) {
                returnSeconds--;
                lastSecondUpdate = now;
            }
        }
    }
}