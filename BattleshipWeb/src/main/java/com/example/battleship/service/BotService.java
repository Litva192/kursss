package com.example.battleship.service;

import com.example.battleship.model.Board;
import com.example.battleship.model.ShotResult;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class BotService {
    private final Random rnd = new Random();

    public ShotResult makeMove(Board opponentBoard) {
        int[][] snap = opponentBoard.snapshot();

        List<int[]> candidates = new ArrayList<>();
        for (int y = 0; y < 10; y++)
            for (int x = 0; x < 10; x++)
                if (snap[y][x] == 2) {
                    addIfAvailable(snap, candidates, x + 1, y);
                    addIfAvailable(snap, candidates, x - 1, y);
                    addIfAvailable(snap, candidates, x, y + 1);
                    addIfAvailable(snap, candidates, x, y - 1);
                }

        int tx, ty;
        if (!candidates.isEmpty()) {
            int[] c = candidates.get(rnd.nextInt(candidates.size()));
            tx = c[0]; ty = c[1];
        } else {
            while (true) {
                tx = rnd.nextInt(10);
                ty = rnd.nextInt(10);
                if (snap[ty][tx] == 0 || snap[ty][tx] == 1) break;
            }
        }
        return opponentBoard.shot(tx, ty);
    }

    private void addIfAvailable(int[][] snap, List<int[]> list, int x, int y) {
        if (x >= 0 && x < 10 && y >= 0 && y < 10) {
            if (snap[y][x] == 0 || snap[y][x] == 1) list.add(new int[]{x, y});
        }
    }
}

