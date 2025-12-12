package com.example.battleship.model;

public class GameState {
    public String roomId;
    public String p1Id;
    public String p2Id; // "BOT" или второй игрок

    public Board p1Board = new Board();
    public Board p2Board = new Board();

    // WAITING: создаётся и идёт расстановка; READY: оба готовы; PLAYING: идёт игра; GAMEOVER
    public String status = "WAITING";

    // Готовность игроков (для PvP)
    public boolean p1BoardReady = false;
    public boolean p2BoardReady = false;

    // Чей сейчас ход (playerId)
    public String turnPlayerId;

    public long createdAt = System.currentTimeMillis();
}
