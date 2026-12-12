package pl.tp.checkers.server;

import java.util.concurrent.locks.ReentrantLock;
import pl.tp.checkers.logic.Game;
import pl.tp.checkers.logic.MoveResult;
import pl.tp.checkers.model.Move;
import pl.tp.checkers.protocol.Protocol;

/**
 * Jedna rozgrywka dwóch graczy: odbiera ich komunikaty i rozsyła wyniki.
 *
 * <p>GRASP Controller: tłumaczy komunikaty protokołu na wywołania fasady {@link Game}.
 * Zależy tylko od interfejsów {@link Game} i {@link Player} (Dependency Inversion).
 */
public class GameSession {

    private static final String MOVE_PREFIX = Protocol.MOVE + Protocol.SEPARATOR;

    private final Game game;
    private final Player white;
    private final Player black;
    // Oba wątki graczy wołają sesję; ReentrantLock zamiast synchronized, bo tak każe PMD.
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * Tworzy sesję dla dwóch graczy.
     *
     * @param game logika gry
     * @param white gracz białymi
     * @param black gracz czarnymi
     */
    public GameSession(Game game, Player white, Player black) {
        this.game = game;
        this.white = white;
        this.black = black;
    }

    /** Ogłasza start gry: obaj gracze dostają START, planszę i turę. */
    public void start() {
        lock.lock();
        try {
            broadcast(Protocol.START);
            broadcastState();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Obsługuje linię wysłaną przez gracza.
     *
     * @param player autor komunikatu
     * @param line linia protokołu, np. "MOVE A3-B4"
     */
    public void handleMessage(Player player, String line) {
        lock.lock();
        try {
            handle(player, line);
        } finally {
            lock.unlock();
        }
    }

    private void handle(Player player, String line) {
        if (!line.startsWith(MOVE_PREFIX)) {
            player.send(message(Protocol.INVALID, "Unknown command"));
            return;
        }
        final Move move;
        try {
            move = Move.parse(line.substring(MOVE_PREFIX.length()));
        } catch (IllegalArgumentException e) {
            player.send(message(Protocol.INVALID, e.getMessage()));
            return;
        }
        final MoveResult result = game.makeMove(player.getColor(), move);
        if (!result.valid()) {
            player.send(message(Protocol.INVALID, result.message()));
            return;
        }
        broadcast(message(Protocol.MOVED, player.getColor().name(), move.toString()));
        broadcastState();
    }

    /**
     * Obsługuje rozłączenie gracza: przeciwnik dostaje OPPONENT_LEFT, gra się kończy.
     *
     * @param player gracz, który wyszedł
     */
    public void playerLeft(Player player) {
        lock.lock();
        try {
            if (!game.isFinished()) {
                (player.equals(white) ? black : white).send(Protocol.OPPONENT_LEFT);
                game.finish();
            }
        } finally {
            lock.unlock();
        }
    }

    private void broadcastState() {
        broadcast(message(Protocol.BOARD, game.getBoardState()));
        broadcast(message(Protocol.TURN, game.getCurrentPlayer().name()));
    }

    private void broadcast(String msg) {
        white.send(msg);
        black.send(msg);
    }

    private static String message(String... parts) {
        return String.join(Protocol.SEPARATOR, parts);
    }
}
