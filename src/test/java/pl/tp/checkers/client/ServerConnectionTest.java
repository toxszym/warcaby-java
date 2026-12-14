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

    private ServerSocket serverSocket;
    private ServerConnection connection;
    private Socket server;

    @BeforeEach
    void setUp() throws IOException {
        serverSocket = new ServerSocket(0);
        connection = new ServerConnection(new Socket("localhost", serverSocket.getLocalPort()));
        server = serverSocket.accept();
    }

    @AfterEach
    void tearDown() throws IOException {
        connection.close();
        server.close();
        serverSocket.close();
    }

    @Test
    void endsLinesWithLineFeedOnEverySystem() throws IOException {
        final byte[] expected = "MOVE A3-B4\n".getBytes(StandardCharsets.UTF_8);
        connection.send("MOVE A3-B4");
        assertArrayEquals(expected, server.getInputStream().readNBytes(expected.length));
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
