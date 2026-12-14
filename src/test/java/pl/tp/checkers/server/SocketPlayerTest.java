package pl.tp.checkers.server;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import pl.tp.checkers.model.Color;

class SocketPlayerTest {

    @Test
    void endsLinesWithLineFeedOnEverySystem() throws IOException {
        try (ServerSocket listener = new ServerSocket(0);
                Socket client = new Socket("localhost", listener.getLocalPort());
                Socket accepted = listener.accept()) {
            new SocketPlayer(accepted, Color.WHITE).send("TURN WHITE");
            assertArrayEquals("TURN WHITE\n".getBytes(StandardCharsets.UTF_8),
                    client.getInputStream().readNBytes(11));
        }
    }
}
