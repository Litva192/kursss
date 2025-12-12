package com.example.battleship.model;

import java.util.*;

public class Board {
    // 0 пусто, 1 корабль, 2 попадание, 3 промах
    private final int[][] cells = new int[10][10];
    private final int[][] shipId = new int[10][10];
    private int nextShipId = 1;
    private final Map<Integer, Integer> shipCellsRemaining = new HashMap<>();
    private int totalShipCellsRemaining = 0;

    // 🔹 учёт количества кораблей по длинам
    private final Map<Integer, Integer> shipCount = new HashMap<>();

    public int[][] getCells() { return cells; }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < 10 && y >= 0 && y < 10;
    }

    private boolean areaFree(int x, int y, int len, boolean horizontal) {
        int x0 = Math.max(0, x - 1);
        int y0 = Math.max(0, y - 1);
        int x1 = Math.min(9, (horizontal ? x + len - 1 : x) + 1);
        int y1 = Math.min(9, (horizontal ? y : y + len - 1) + 1);
        for (int yy = y0; yy <= y1; yy++) {
            for (int xx = x0; xx <= x1; xx++) {
                if (cells[yy][xx] == 1) return false;
            }
        }
        return true;
    }

    public ShotResult shot(int x, int y) {
        if (!inBounds(x, y)) return ShotResult.error("Out of bounds");
        int val = cells[y][x];
        if (val == 2 || val == 3) return ShotResult.error("Already shot here");

        if (val == 1) {
            cells[y][x] = 2;
            int sid = shipId[y][x];
            int left = shipCellsRemaining.getOrDefault(sid, 0) - 1;
            shipCellsRemaining.put(sid, left);
            totalShipCellsRemaining--;
            boolean sunk = left == 0;
            if (totalShipCellsRemaining == 0) return ShotResult.gameOver(x, y);
            return ShotResult.hit(x, y, sunk);
        } else if (val == 0) {
            cells[y][x] = 3;
            return ShotResult.miss(x, y);
        }
        return ShotResult.error("Invalid cell");
    }

    public boolean placeShip(int x, int y, int len, boolean horizontal) {
        if (horizontal && x + len > 10) return false;
        if (!horizontal && y + len > 10) return false;

        for (int i = 0; i < len; i++) {
            int cx = horizontal ? x + i : x;
            int cy = horizontal ? y : y + i;
            if (!inBounds(cx, cy) || cells[cy][cx] != 0) return false;
        }
        if (!areaFree(x, y, len, horizontal)) return false;

        // 🔹 проверка лимита
        int allowed = switch (len) {
            case 4 -> 1;
            case 3 -> 2;
            case 2 -> 3;
            case 1 -> 4;
            default -> 0;
        };
        int current = shipCount.getOrDefault(len, 0);
        if (current >= allowed) return false;

        int sid = nextShipId++;
        for (int i = 0; i < len; i++) {
            int cx = horizontal ? x + i : x;
            int cy = horizontal ? y : y + i;
            cells[cy][cx] = 1;
            shipId[cy][cx] = sid;
        }
        shipCellsRemaining.put(sid, len);
        totalShipCellsRemaining += len;
        shipCount.put(len, current + 1);
        return true;
    }

    public boolean fleetComplete() {
        return shipCount.getOrDefault(4,0) == 1 &&
                shipCount.getOrDefault(3,0) == 2 &&
                shipCount.getOrDefault(2,0) == 3 &&
                shipCount.getOrDefault(1,0) == 4;
    }

    public int[][] mask(boolean hideShips) {
        int[][] copy = new int[10][10];
        for (int yy = 0; yy < 10; yy++) {
            for (int xx = 0; xx < 10; xx++) {
                int v = cells[yy][xx];
                copy[yy][xx] = (hideShips && v == 1) ? 0 : v;
            }
        }
        return copy;
    }

    public int[][] snapshot() {
        int[][] copy = new int[10][10];
        for (int yy = 0; yy < 10; yy++) {
            System.arraycopy(cells[yy], 0, copy[yy], 0, 10);
        }
        return copy;
    }

    public void autoFleet() {
        reset();
        Random rnd = new Random();
        int[] lengths = {4,3,3,2,2,2,1,1,1,1};
        for (int len : lengths) {
            boolean placed = false;
            int attempts = 0;
            while (!placed && attempts++ < 500) {
                int x = rnd.nextInt(10);
                int y = rnd.nextInt(10);
                boolean horizontal = rnd.nextBoolean();
                placed = placeShip(x, y, len, horizontal);
            }
            if (!placed) {
                reset();
                autoFleet();
                return;
            }
        }
    }

    public void reset() {
        for (int yy = 0; yy < 10; yy++) {
            for (int xx = 0; xx < 10; xx++) {
                cells[yy][xx] = 0;
                shipId[yy][xx] = 0;
            }
        }
        shipCellsRemaining.clear();
        shipCount.clear();
        nextShipId = 1;
        totalShipCellsRemaining = 0;
    }
}

