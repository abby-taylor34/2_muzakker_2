package com.mimicry.Maps;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParsedMapData {
    private String mapId;
    private int width;
    private int height;
    private int[] tiles;
    private int tilesetWidth;
    private int tilesetHeight;
}