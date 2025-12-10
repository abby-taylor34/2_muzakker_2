package com.mimicry.Maps;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Random;

@Service
public class MapsService {

    private final MapsRepository mapsRepository;
    private final Random random = new Random();
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    public MapsService(MapsRepository mapsRepository) {
        this.mapsRepository = mapsRepository;
    }

    public ParsedMapData getMapDataForFrontend(Maps map) throws IOException {
        ParsedMapData parsedMapData = new ParsedMapData();
        parsedMapData.setName(map.getName());
        parsedMapData.setMapId(map.getMapId());
        parsedMapData.setWidth(map.getWidth());
        parsedMapData.setHeight(map.getHeight());
        parsedMapData.setTilesetWidth(map.getTilesetWidth());
        parsedMapData.setTilesetHeight(map.getTilesetHeight());
        parsedMapData.setFilePath(map.getFilePath());
        parsedMapData.setTilesetPath(map.getTilesetPath());

        return parsedMapData;
    }
}
