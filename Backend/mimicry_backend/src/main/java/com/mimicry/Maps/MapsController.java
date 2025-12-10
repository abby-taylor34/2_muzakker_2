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

    @GetMapping("/{gameId}/map")
    public ResponseEntity<ParsedMapData> getGameMap(@PathVariable Long gameId) {
        try {
            GameSession session = GameManager.getGame(gameId);
            if (session == null) {
                return ResponseEntity.notFound().build();
            }

            Maps map = session.getMap();
            ParsedMapData mapData = mapService.getMapDataForFrontend(map);

            return ResponseEntity.ok(mapData);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/mapImplement")
    public void inputMapsIntoTable(){
        Maps stone_golem = new Maps("SGM", "Stone Golem Map", 128, 128, 21, 2,  );
    }
}