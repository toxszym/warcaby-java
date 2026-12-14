package pl.tp.checkers.server;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import pl.tp.checkers.model.Color;

class SocketPlayerTest {

    @Test
    void endsLinesWithLineFeedOnEverySystem() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(0);
                Socket client = new Socket("localhost", serverSocket.getLocalPort());
                Socket accepted = serverSocket.accept()) {
            final byte[] expected = "TURN WHITE\n".getBytes(StandardCharsets.UTF_8);
            new SocketPlayer(accepted, Color.WHITE).send("TURN WHITE");
            assertArrayEquals(expected, client.getInputStream().readNBytes(expected.length));
        }
    }

    @Test
    void forwardsLinesUntilQuitThenReportsLeaving() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(0);
                Socket client = new Socket("localhost", serverSocket.getLocalPort());
                Socket accepted = serverSocket.accept()) {
            final SocketPlayer player = new SocketPlayer(accepted, Color.WHITE);
            final GameSession session = mock(GameSession.class);
            client.getOutputStream().write("MOVE C3-D4\nQUIT\n".getBytes(StandardCharsets.UTF_8));

            player.listen(session);

            verify(session).handleMessage(player, "MOVE C3-D4");
            verify(session, never()).handleMessage(any(), eq("QUIT"));
            verify(session).playerLeft(player);
        }
    }
}
