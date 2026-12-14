package pl.tp.checkers.client;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import pl.tp.checkers.protocol.Protocol;

/**
 * Połączenie klienta z serwerem: wysyła linie i przekazuje odebrane linie słuchaczowi.
 *
 * <p>Sama komunikacja, bez interpretacji komunikatów (tym zajmuje się słuchacz).
 */
public class ServerConnection implements Closeable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    // Ustawiane przy wyjściu gracza: wtedy zamknięcie połączenia jest oczekiwane, nie zgłaszamy go.
    private final AtomicBoolean quitting = new AtomicBoolean();

    /**
     * Tworzy połączenie na otwartym gnieździe.
     *
     * @param socket gniazdo połączone z serwerem
     * @throws IOException gdy nie da się otworzyć strumieni gniazda
     */
    public ServerConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(socket.getOutputStream(), false, StandardCharsets.UTF_8);
    }

    /**
     * Wysyła jedną linię protokołu.
     *
     * @param msg komunikat, np. "MOVE A3-B4"
     */
    public void send(String msg) {
        // Zawsze \n, nie println: na Windows println wysłałby \r\n i protokół zależałby od systemu.
        out.print(msg + "\n");
        out.flush();
    }

    /** Wysyła QUIT. Zamknięcie połączenia po nim nie jest już zgłaszane słuchaczowi. */
    public void quit() {
        quitting.set(true);
        send(Protocol.QUIT);
    }

    /**
     * Czyta komunikaty serwera aż do rozłączenia i przekazuje je słuchaczowi.
     *
     * @param listener odbiorca komunikatów
     */
    public void listen(ServerMessageListener listener) {
        try (socket) {
            String line = in.readLine();
            while (line != null) {
                listener.onMessage(line);
                line = in.readLine();
            }
        } catch (IOException ignored) {
            // Zerwane albo zamknięte połączenie kończy nasłuch tak samo jak koniec strumienia.
        } finally {
            if (!quitting.get()) {
                listener.onConnectionClosed();
            }
        }
    }

    /**
     * Sprawdza, czy połączenie zostało już zamknięte.
     *
     * @return true po rozłączeniu
     */
    public boolean isClosed() {
        return socket.isClosed();
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
