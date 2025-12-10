package com.mimicry.Maps;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParsedMapData {
    private Long id;
    private String name;
    private String mapId;
    private int width;
    private int height;
    private int tilesetWidth;
    private int tilesetHeight;
    private String filePath;
    private String tilesetPath;
}