package pl.tp.checkers.client;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServerConnectionTest {

    private ServerSocket listener;
    private ServerConnection connection;
    private Socket server;

    @BeforeEach
    void setUp() throws IOException {
        listener = new ServerSocket(0);
        connection = new ServerConnection(new Socket("localhost", listener.getLocalPort()));
        server = listener.accept();
    }

    @AfterEach
    void tearDown() throws IOException {
        connection.close();
        server.close();
        listener.close();
    }

    @Test
    void endsLinesWithLineFeedOnEverySystem() throws IOException {
        connection.send("MOVE A3-B4");
        assertArrayEquals("MOVE A3-B4\n".getBytes(StandardCharsets.UTF_8),
                server.getInputStream().readNBytes(11));
    }

    @Test
    void reportsClosingByServer() throws IOException {
        final ServerMessageListener listener = mock(ServerMessageListener.class);
        server.close();
        connection.listen(listener);
        verify(listener).onConnectionClosed();
    }

    @Test
    void staysQuietWhenPlayerQuits() throws IOException {
        final ServerMessageListener listener = mock(ServerMessageListener.class);
        connection.quit();
        server.close();
        connection.listen(listener);
        verify(listener, never()).onConnectionClosed();
    }
}
