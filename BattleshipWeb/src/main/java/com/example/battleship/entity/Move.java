package com.example.battleship.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Move {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne private Game game;
    @ManyToOne private Player player;

    private String move; // например "A5"
    private LocalDateTime moveTime = LocalDateTime.now();
}
