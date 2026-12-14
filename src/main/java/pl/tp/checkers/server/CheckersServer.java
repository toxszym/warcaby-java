package pl.tp.checkers.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import pl.tp.checkers.logic.CheckersGame;
import pl.tp.checkers.logic.StandardBoardFactory;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.protocol.Protocol;

/**
 * Serwer warcabów: paruje połączenia po dwa i każdej parze daje osobną {@link GameSession}.
 *
 * <p>Uruchomienie: {@code mvn -q compile exec:java@server}, opcjonalnie z numerem portu.
 */
public final class CheckersServer {

    private CheckersServer() {
    }

    /**
     * Uruchamia serwer.
     *
     * @param args opcjonalnie port, domyślnie {@link Protocol#DEFAULT_PORT}
     * @throws IOException gdy nie da się otworzyć portu albo przyjąć połączenia
     */
    public static void main(String[] args) throws IOException {
        final int port = args.length > 0 ? Integer.parseInt(args[0]) : Protocol.DEFAULT_PORT;
        try (ServerSocket listener = new ServerSocket(port);
                ExecutorService pool = Executors.newCachedThreadPool()) {
            System.out.println("Checkers server listening on port " + port);
            while (true) {
                startGame(listener, pool);
            }
        }
    }

    /** Czeka na dwóch graczy i uruchamia ich wspólną sesję. */
    private static void startGame(ServerSocket listener, ExecutorService pool) throws IOException {
        // shortcut: rozłączenie białego przed dołączeniem czarnego nie jest wykrywane.
        final SocketPlayer white = new SocketPlayer(listener.accept(), Color.WHITE);
        white.send(Protocol.build(Protocol.WELCOME, Color.WHITE.name()));
        white.send(Protocol.build(Protocol.MESSAGE, "Waiting for opponent"));
        final SocketPlayer black = new SocketPlayer(listener.accept(), Color.BLACK);
        black.send(Protocol.build(Protocol.WELCOME, Color.BLACK.name()));

        final GameSession session = new GameSession(
                new CheckersGame(new StandardBoardFactory()), white, black);
        session.start();
        pool.execute(() -> white.listen(session));
        pool.execute(() -> black.listen(session));
    }
}
