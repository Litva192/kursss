package com.example.battleship.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne private Player player1;
    @ManyToOne private Player player2;
    @ManyToOne private Player winner;

    private LocalDateTime date = LocalDateTime.now();
}
