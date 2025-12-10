package com.mimicry.Maps;

import com.mimicry.Game.GameSession;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Entity
@Table(name = "maps")
public class Maps {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "map_name", nullable = false)
    private String name;

    @Column(name = "map_id", unique = true, nullable = false)
    private String mapId;

    @Column(name = "width", nullable = false)
    private int width;

    @Column(name = "height", nullable = false)
    private int height;

    @Column(name = "tileset_height", nullable = false)
    private int tilesetHeight;

    @Column(name = "tileset_width", nullable = false)
    private int tilesetWidth;

    // NEW: Path to Tiled JSON file
    @Column(name = "file_path")
    private String filePath;

    // NEW: Can enable/disable maps
    @Column(name = "active")
    private boolean active = true;

    @ElementCollection
    @CollectionTable(name = "map_bitmap_codes",
            joinColumns = @JoinColumn(name = "map_id"))
    @Column(name = "code")
    private List<Integer> bitmapCodes = new ArrayList<>();

    public Maps() {
    }

    public Maps(String name, List<Integer> bitmapCodes) {
        this.name = name;
        this.bitmapCodes = bitmapCodes != null ? new ArrayList<>(bitmapCodes) : new ArrayList<>();
    }

    public Maps(String mapId, String name, int width, int height, int tilesetWidth, int tilesetHeight, String filePath) {
        this.mapId = mapId;
        this.name = name;
        this.width = width;
        this.height = height;
        this.tilesetWidth = tilesetWidth;
        this.tilesetHeight = tilesetHeight;
        this.filePath = filePath;
        this.active = true;
    }

    public GameSession.Position[] getCornerSpawns(float margin) {
        float maxX = width - 1 - margin;
        float maxY = height - 1 - margin;

        return new GameSession.Position[]{
                new GameSession.Position(margin, margin),
                new GameSession.Position(maxX, margin),
                new GameSession.Position(margin, maxY),
                new GameSession.Position(maxX, maxY)
        };
    }

    // NEW: Get center position
    public GameSession.Position getCenterPosition() {
        return new GameSession.Position((width - 1) / 2.0f, (height - 1) / 2.0f);
    }

    // NEW: Get random position
    public GameSession.Position getRandomPosition(Random rand, float margin) {
        float x = rand.nextFloat() * (width - 2 * margin) + margin;
        float y = rand.nextFloat() * (height - 2 * margin) + margin;
        return new GameSession.Position(x, y);
    }

    // Existing getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Integer> getBitmapCodes() {
        return bitmapCodes;
    }

    public void setBitmapCodes(List<Integer> bitmapCodes) {
        this.bitmapCodes = bitmapCodes != null ? new ArrayList<>(bitmapCodes) : new ArrayList<>();
    }

    // NEW: Getters and setters for new fields
    public String getMapId() {
        return mapId;
    }

    public void setMapId(String mapId) {
        this.mapId = mapId;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void remove(Long gameId) {
        // TBD
    }
}