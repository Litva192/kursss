package com.example.battleship;

import com.example.battleship.entity.*;
import com.example.battleship.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final PlayerRepository playerRepo;
    private final GameRepository gameRepo;
    private final MoveRepository moveRepo;

    public DataLoader(PlayerRepository playerRepo, GameRepository gameRepo, MoveRepository moveRepo) {
        this.playerRepo = playerRepo;
        this.gameRepo = gameRepo;
        this.moveRepo = moveRepo;
    }

    @Override
    public void run(String... args) {
        Player p1 = new Player(); p1.setName("Alice"); p1.setScore(10);
        Player p2 = new Player(); p2.setName("Bob"); p2.setScore(8);
        playerRepo.save(p1); playerRepo.save(p2);

        Game game = new Game();
        game.setPlayer1(p1); game.setPlayer2(p2); game.setWinner(p1);
        gameRepo.save(game);

        Move m1 = new Move(); m1.setGame(game); m1.setPlayer(p1); m1.setMove("A5");
        Move m2 = new Move(); m2.setGame(game); m2.setPlayer(p2); m2.setMove("B3");
        moveRepo.save(m1); moveRepo.save(m2);

        System.out.println("Игроки, партия и ходы сохранены в БД!");
    }
}
