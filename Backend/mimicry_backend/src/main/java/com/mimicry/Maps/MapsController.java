package com.mimicry.Maps;

import com.mimicry.Game.GameManager;
import com.mimicry.Game.GameSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/game")
public class MapsController {

    @Autowired
    private MapsService mapService;

    @Autowired
    private MapsRepository mapsRepository;

//    @GetMapping("/{gameId}/map")
//    public ResponseEntity<ParsedMapData> getGameMap(@PathVariable Long gameId) {
//        try {
//            GameSession session = GameManager.getGame(gameId);
//            if (session == null) {
//                return ResponseEntity.notFound().build();
//            }
//
//            Maps map = session.getMap();
//            ParsedMapData mapData = mapService.getMapDataForFrontend(map);
//
//            return ResponseEntity.ok(mapData);
//        } catch (IOException e) {
//            return ResponseEntity.internalServerError().build();
//        }
//    }

    @PostMapping("/mapImplement")
    public ResponseEntity<String> inputMapsIntoTable(){
        try{
            Maps stone_golem = new Maps("Stone Golem Map", "SGM", 128, 128, 21, 2, "mapCodes/final_single-layer_sg.json", "final_sg_tileset");
            Maps sabertooth = new Maps("Sabertooth Map", "STM", 45, 45, 10, 2, "mapCodes/final_single-layer_sabertooth.json", "final_sabertooth_tileset_v2");
            Maps waypoint = new Maps("Waypoint Critter Map", "WPCM", 45, 45, 6, 4, "mapCodes/final_waypoint_map.json", "final_waypoint_tileset");
            Maps mrfrog = new Maps("Mr. Frog Map", "MFM", 128, 128, 12, 3, "mapCodes/snow_frog_single-layer.json", "final_snow_tileset");

            mapsRepository.save(stone_golem);
            mapsRepository.save(sabertooth);
            mapsRepository.save(waypoint);
            mapsRepository.save(mrfrog);

            return ResponseEntity.ok("Success");
        } catch (Exception e){
            return ResponseEntity.internalServerError().body("Failed to insert maps: " + e.getMessage());
        }

    }

    @GetMapping("/{id}")
    public ResponseEntity<ParsedMapData> getMap(@PathVariable Long id){
        try {
            Maps map = mapsRepository.findById(id).get();
            ParsedMapData data = mapService.getMapDataForFrontend(map);
            return ResponseEntity.ok(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}