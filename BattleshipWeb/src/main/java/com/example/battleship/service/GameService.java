package com.example.battleship.service;

import com.example.battleship.model.Board;
import com.example.battleship.model.GameState;
import com.example.battleship.model.Messages;
import com.example.battleship.model.ShotResult;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GameService {
    private final Map<String, GameState> rooms = new HashMap<>();

    // Создать комнату против бота
    public String createRoomVsBot(String playerId) {
        String roomId = "room-" + System.currentTimeMillis();
        GameState g = new GameState();
        g.roomId = roomId;
        g.p1Id = playerId;
        g.p2Id = "BOT";
        g.status = "WAITING";
        rooms.put(roomId, g);
        return roomId;
    }

    // Создать комнату для PvP (один игрок)
    public String createRoom(String playerId) {
        String roomId = "room-" + System.currentTimeMillis();
        GameState g = new GameState();
        g.roomId = roomId;
        g.p1Id = playerId;
        g.status = "WAITING";
        rooms.put(roomId, g);
        return roomId;
    }

    // Создать комнату для PvP сразу с двумя игроками
    public String createRoomPvP(String p1Id, String p2Id) {
        String roomId = "room-" + System.currentTimeMillis();
        GameState g = new GameState();
        g.roomId = roomId;
        g.p1Id = p1Id;
        g.p2Id = p2Id;
        g.status = "WAITING";
        rooms.put(roomId, g);
        return roomId;
    }

    // Подключить второго игрока
    public boolean joinRoom(String roomId, String playerId) {
        GameState g = rooms.get(roomId);
        if (g == null || g.p2Id != null) return false;
        g.p2Id = playerId;
        return true;
    }

    // Получить комнату
    public Optional<GameState> getRoom(String roomId) {
        return Optional.ofNullable(rooms.get(roomId));
    }

    // Список всех комнат
    public List<GameState> listRooms() {
        return new ArrayList<>(rooms.values());
    }

    // Ручная расстановка корабля
    public boolean placeShip(String roomId, String playerId, int x, int y, int len, boolean horizontal) {
        GameState g = rooms.get(roomId);
        if (g == null) return false;
        if (!"WAITING".equals(g.status)) return false; // только до старта игры
        Board board = playerId.equals(g.p1Id) ? g.p1Board : playerId.equals(g.p2Id) ? g.p2Board : null;
        if (board == null) return false;
        return board.placeShip(x, y, len, horizontal);
    }

    // Игрок закончил расстановку
    public boolean setReady(String roomId, String playerId) {
        GameState g = rooms.get(roomId);
        if (g == null) return false;

        if ("BOT".equals(g.p2Id)) {
            if (!g.p1Board.fleetComplete()) return false;
            g.p2Board.autoFleet();
            g.p1BoardReady = true;
            g.p2BoardReady = true;
            g.status = "READY";
            return true;
        }

        if (playerId.equals(g.p1Id)) {
            if (!g.p1Board.fleetComplete()) return false;
            g.p1BoardReady = true;
        } else if (playerId.equals(g.p2Id)) {
            if (!g.p2Board.fleetComplete()) return false;
            g.p2BoardReady = true;
        } else return false;

        if (g.p1BoardReady && g.p2BoardReady) {
            g.status = "READY";
        }
        return true;
    }

    // Старт игры
    public Messages.Update startGame(GameState g) {
        if (!"READY".equals(g.status)) {
            Messages.Update err = new Messages.Update();
            err.event = "ERROR";
            err.status = g.status;
            err.message = "Game not READY";
            return err;
        }
        g.status = "PLAYING";
        g.turnPlayerId = g.p1Id;

        Messages.Update up = new Messages.Update();
        up.roomId = g.roomId;
        up.event = "START";
        up.playerId = g.p1Id;
        up.status = g.status;
        up.turnPlayerId = g.turnPlayerId;
        up.yourBoard = g.p1Board.mask(false);
        up.enemyBoardMask = g.p2Board.mask(true);
        return up;
    }

    // Проверка: чей ход
    public boolean isPlayersTurn(GameState g, String playerId) {
        return g.turnPlayerId != null && g.turnPlayerId.equals(playerId);
    }

    // Смена хода
    public void switchTurn(GameState g) {
        if (g.turnPlayerId == null || g.turnPlayerId.equals(g.p2Id)) {
            g.turnPlayerId = g.p1Id;
        } else {
            g.turnPlayerId = g.p2Id;
        }
    }

    // Выстрел
    public ShotResult doShot(GameState g, String playerId, int x, int y) {
        if (!"PLAYING".equals(g.status)) return ShotResult.error("Game not in PLAYING state");
        if (!isPlayersTurn(g, playerId)) return ShotResult.error("Not your turn");

        ShotResult result = playerId.equals(g.p1Id) ? g.p2Board.shot(x, y) : g.p1Board.shot(x, y);
        if (result.message != null) return result;

        if (result.gameOver) {
            g.status = "GAMEOVER";
        } else if (!result.hit) {
            switchTurn(g);
        }
        return result;
    }

    // Сброс комнаты
    public void resetRoom(String roomId) {
        rooms.remove(roomId);
    }
}

