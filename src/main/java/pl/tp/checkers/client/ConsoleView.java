package pl.tp.checkers.client;

import java.io.PrintStream;
import pl.tp.checkers.protocol.Protocol;

/**
 * Widok konsolowy: zamienia komunikaty serwera na tekst dla gracza.
 *
 * <p>Observer: obserwuje {@link ServerConnection} przez interfejs {@link ServerMessageListener}.
 */
public class ConsoleView implements ServerMessageListener {

    private final PrintStream out;

    /**
     * Tworzy widok piszący do podanego strumienia.
     *
     * @param out strumień wyjścia, zwykle {@code System.out}
     */
    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onMessage(String line) {
        final String command = line.split(Protocol.SEPARATOR, 2)[0];
        final String arg = line.substring(command.length()).strip();
        switch (command) {
            case Protocol.WELCOME -> out.println("You play " + arg);
            case Protocol.MESSAGE -> out.println(arg);
            case Protocol.START -> out.println("Game started. Enter moves like C3-D4, or quit.");
            case Protocol.BOARD -> out.print(BoardRenderer.render(arg));
            case Protocol.TURN -> out.println("Turn: " + arg);
            case Protocol.MOVED -> out.println("Moved: " + arg);
            case Protocol.INVALID -> out.println("Invalid move: " + arg);
            case Protocol.OPPONENT_LEFT ->
                    out.println("Opponent left. Game over, type quit to exit.");
            default -> out.println(line);
        }
    }

    @Override
    public void onConnectionClosed() {
        out.println("Disconnected from server. Press Enter to exit.");
    }
}
