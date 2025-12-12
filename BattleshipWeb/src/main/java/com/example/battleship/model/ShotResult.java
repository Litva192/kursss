package com.example.battleship.model;

public class ShotResult {
    public boolean hit;
    public boolean sunk;
    public boolean gameOver;
    public int x;
    public int y;
    public String message;

    public static ShotResult hit(int x, int y, boolean sunk) {
        ShotResult r = new ShotResult();
        r.hit = true; r.sunk = sunk; r.x = x; r.y = y;
        return r;
    }
    public static ShotResult miss(int x, int y) {
        ShotResult r = new ShotResult();
        r.hit = false; r.x = x; r.y = y;
        return r;
    }
    public static ShotResult gameOver(int x, int y) {
        ShotResult r = new ShotResult();
        r.hit = true; r.sunk = true; r.gameOver = true;
        r.x = x; r.y = y;
        return r;
    }
    public static ShotResult error(String msg) {
        ShotResult r = new ShotResult();
        r.message = msg;
        return r;
    }
}
