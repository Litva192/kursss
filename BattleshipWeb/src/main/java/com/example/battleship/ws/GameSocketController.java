package com.example.battleship.ws;

import com.example.battleship.model.GameState;
import com.example.battleship.model.Messages;
import com.example.battleship.model.ShotResult;
import com.example.battleship.service.BotService;
import com.example.battleship.service.GameService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class GameSocketController {
    private final GameService gameService;
    private final BotService botService;
    private final SimpMessagingTemplate messagingTemplate;

    public GameSocketController(GameService gameService,
                                BotService botService,
                                SimpMessagingTemplate messagingTemplate) {
        this.gameService = gameService;
        this.botService = botService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/ready")
    public void ready(@Payload Messages.Ready msg) {
        GameState g = gameService.getRoom(msg.roomId).orElseThrow();
        Messages.Update up = gameService.startGame(g);
        messagingTemplate.convertAndSend("/topic/" + msg.roomId, up);

        // Если стартуем против бота и первый ход игрока, ничего не делаем.
        // Если вдруг первый ход бота (не по нашим правилам), запустим цикл бота.
        if ("BOT".equals(g.turnPlayerId) && "PLAYING".equals(g.status)) {
            runBotTurnLoop(msg.roomId, g);
        }
    }

    @MessageMapping("/shot")
    public void shot(@Payload Messages.Shot msg) {
        GameState g = gameService.getRoom(msg.roomId).orElseThrow();
        ShotResult r = gameService.doShot(g, msg.playerId, msg.x, msg.y);

        // Отправляем событие результата выстрела игрока
        Messages.Update up = new Messages.Update();
        up.roomId = msg.roomId;
        up.playerId = msg.playerId;
        up.status = g.status;
        up.turnPlayerId = g.turnPlayerId;
        up.x = msg.x;
        up.y = msg.y;
        if (r.message != null) {
            up.event = "ERROR";
            up.message = r.message;
        } else if (r.gameOver) {
            up.event = "GAMEOVER";
        } else if (r.sunk) {
            up.event = "SUNK";
        } else if (r.hit) {
            up.event = "HIT";
        } else {
            up.event = "MISS";
        }
        up.yourBoard = g.p1Id.equals(msg.playerId) ? g.p1Board.mask(false) : g.p2Board.mask(false);
        up.enemyBoardMask = g.p1Id.equals(msg.playerId) ? g.p2Board.mask(true) : g.p1Board.mask(true);
        messagingTemplate.convertAndSend("/topic/" + msg.roomId, up);

        // Если игра не окончена и соперник — бот, запускаем цикл его ходов:
        // бот стреляет до первого промаха или конца игры.
        if ("BOT".equals(g.p2Id) && "PLAYING".equals(g.status) && "BOT".equals(g.turnPlayerId)) {
            runBotTurnLoop(msg.roomId, g);
        } else {
            // Для PvP — если произошёл промах (ход сменился), сообщим о новом ходе
            if (!"ERROR".equals(up.event) && !"GAMEOVER".equals(up.event) && !"HIT".equals(up.event) && !"SUNK".equals(up.event)) {
                Messages.Update turnUp = new Messages.Update();
                turnUp.roomId = msg.roomId;
                turnUp.event = "TURN";
                turnUp.status = g.status;
                turnUp.turnPlayerId = g.turnPlayerId;
                messagingTemplate.convertAndSend("/topic/" + msg.roomId, turnUp);
            }
        }
    }

    // Цикл хода бота: стреляет подряд, пока попадает или до конца игры
    private void runBotTurnLoop(String roomId, GameState g) {
        while ("BOT".equals(g.turnPlayerId) && "PLAYING".equals(g.status)) {
            ShotResult botResult = botService.makeMove(g.p1Board);

            Messages.Update botUp = new Messages.Update();
            botUp.roomId = roomId;
            botUp.playerId = "BOT";
            botUp.status = g.status;
            botUp.turnPlayerId = g.turnPlayerId;
            botUp.x = botResult.x;
            botUp.y = botResult.y;
            botUp.event = botResult.gameOver ? "GAMEOVER"
                    : (botResult.sunk ? "SUNK" : (botResult.hit ? "HIT" : "MISS"));
            botUp.yourBoard = g.p2Board.mask(false);
            botUp.enemyBoardMask = g.p1Board.mask(true);
            messagingTemplate.convertAndSend("/topic/" + roomId, botUp);

            if (botResult.gameOver) {
                g.status = "GAMEOVER";
                break;
            }
            if (!botResult.hit) {
                gameService.switchTurn(g);
                Messages.Update turnUp = new Messages.Update();
                turnUp.roomId = roomId;
                turnUp.event = "TURN";
                turnUp.status = g.status;
                turnUp.turnPlayerId = g.turnPlayerId;
                messagingTemplate.convertAndSend("/topic/" + roomId, turnUp);
                break;
            }
            // если было попадание — цикл продолжится автоматически
        }
    }

    @MessageMapping("/place")
    public void place(@Payload Messages.Place msg) {
        boolean ok = gameService.placeShip(msg.roomId, msg.playerId, msg.x, msg.y, msg.len, msg.horizontal);
        GameState g = gameService.getRoom(msg.roomId).orElseThrow();

        Messages.Update up = new Messages.Update();
        up.roomId = msg.roomId;
        up.playerId = msg.playerId;
        up.event = ok ? "PLACE_OK" : "PLACE_FAIL";
        up.status = g.status;
        up.yourBoard = msg.playerId.equals(g.p1Id) ? g.p1Board.mask(false) : g.p2Board.mask(false);
        // enemyBoardMask не трогаем при расстановке
        messagingTemplate.convertAndSend("/topic/" + msg.roomId, up);
    }
}
