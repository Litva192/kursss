package com.example.battleship.controller;

import com.example.battleship.model.GameState;
import com.example.battleship.service.GameService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/game")
public class GameRestController {
    private final GameService gameService;

    public GameRestController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/create-vs-bot")
    public String createRoomVsBot(@RequestParam String playerId) {
        return gameService.createRoomVsBot(playerId);
    }

    @PostMapping("/create")
    public String createRoom(@RequestParam String playerId) {
        return gameService.createRoom(playerId);
    }

    @PostMapping("/create-pvp")
    public String createRoomPvP(@RequestParam String p1, @RequestParam String p2) {
        return gameService.createRoomPvP(p1, p2);
    }

    @PostMapping("/join")
    public boolean joinRoom(@RequestParam String roomId, @RequestParam String playerId) {
        return gameService.joinRoom(roomId, playerId);
    }

    @GetMapping("/rooms")
    public List<GameState> listRooms() {
        return gameService.listRooms();
    }

    @DeleteMapping("/rooms/{roomId}")
    public void resetRoom(@PathVariable String roomId) {
        gameService.resetRoom(roomId);
    }

    // Ручная расстановка кораблей
    @PostMapping("/place-ship")
    public boolean placeShip(@RequestParam String roomId,
                             @RequestParam String playerId,
                             @RequestParam int x,
                             @RequestParam int y,
                             @RequestParam int len,
                             @RequestParam boolean horizontal) {
        return gameService.placeShip(roomId, playerId, x, y, len, horizontal);
    }

    // Готовность (завершение расстановки)
    @PostMapping("/ready")
    public boolean ready(@RequestParam String roomId, @RequestParam String playerId) {
        return gameService.setReady(roomId, playerId);
    }
}

