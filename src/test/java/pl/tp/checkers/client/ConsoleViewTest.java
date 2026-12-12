package pl.tp.checkers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsoleViewTest {

    private ByteArrayOutputStream buffer;
    private ConsoleView view;

    @BeforeEach
    void setUp() {
        buffer = new ByteArrayOutputStream();
        view = new ConsoleView(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
    }

    @Test
    void translatesProtocolMessages() {
        view.onMessage("WELCOME WHITE");
        view.onMessage("MESSAGE Waiting for opponent");
        view.onMessage("TURN BLACK");
        view.onMessage("MOVED WHITE C3-D4");
        view.onMessage("INVALID Not your turn");
        view.onMessage("OPPONENT_LEFT");

        final String expected =
                """
                You play WHITE
                Waiting for opponent
                Turn: BLACK
                Moved: WHITE C3-D4
                Invalid move: Not your turn
                Opponent left. Game over, type quit to exit.
                """;
        assertEquals(expected, output());
    }

    @Test
    void drawsBoard() {
        final String state = "w" + ".".repeat(63);

        view.onMessage("BOARD " + state);

        assertEquals(BoardRenderer.render(state), output());
    }

    @Test
    void printsUnknownMessageAsIs() {
        view.onMessage("HELLO there");

        assertEquals("HELLO there\n", output());
    }
}
