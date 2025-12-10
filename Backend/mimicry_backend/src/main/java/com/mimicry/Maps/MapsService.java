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
        ClassPathResource resource = new ClassPathResource(map.getFilePath());

        JsonNode root = mapper.readTree(resource.getInputStream());

        int width = root.get("width").asInt();
        int height = root.get("height").asInt();
        /**
         * TODO: implement the tileset width from the repository??
         */
        JsonNode layers = root.get("layers");
        int[] tileData = null;

        for (JsonNode layer : layers) {
            if (layer.get("name").asText().equals("walkable")) {
                JsonNode data = layer.get("data");
                tileData = new int[data.size()];

                for (int i = 0; i < data.size(); i++) {
                    tileData[i] = data.get(i).asInt();
                }
                break;
            }
        }

        if (tileData == null) {
            throw new IllegalStateException("No 'walkable' layer found in map: " + map.getMapId());
        }

        return new ParsedMapData(map.getMapId(), width, height, tileData);
    }
}
