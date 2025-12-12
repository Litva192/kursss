package com.example.battleship.model;

public class Messages {
    public static class Update {
        public String roomId;
        public String playerId;
        public String event;           // START, HIT, MISS, SUNK, GAMEOVER, TURN, READY, ERROR, PLACE_OK, PLACE_FAIL
        public String status;
        public String turnPlayerId;
        public int x;
        public int y;
        public int[][] yourBoard;
        public int[][] enemyBoardMask;
        public String message;
    }

    public static class Shot {
        public String playerId;
        public String roomId;
        public int x;
        public int y;
    }

    public static class Ready {
        public String playerId;
        public String roomId;
    }

    public static class Place {
        public String playerId;
        public String roomId;
        public int x;
        public int y;
        public int len;
        public boolean horizontal;
    }
}
