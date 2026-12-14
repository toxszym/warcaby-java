package pl.tp.checkers.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.protocol.Protocol;

/**
 * Gracz połączony przez gniazdo TCP: sama komunikacja, bez logiki gry.
 *
 * <p>Każdą linię od klienta przekazuje do {@link GameSession}, która decyduje, co z nią zrobić.
 */
public class SocketPlayer implements Player {

    private final Socket socket;
    private final Color color;
    private final BufferedReader in;
    private final PrintWriter out;

    /**
     * Tworzy gracza na otwartym gnieździe.
     *
     * @param socket połączenie z klientem
     * @param color kolor gracza
     * @throws IOException gdy nie da się otworzyć strumieni gniazda
     */
    public SocketPlayer(Socket socket, Color color) throws IOException {
        this.socket = socket;
        this.color = color;
        this.in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(socket.getOutputStream(), false, StandardCharsets.UTF_8);
    }

    @Override
    public Color getColor() {
        return color;
    }

    @Override
    public void send(String msg) {
        // Zawsze \n, nie println: na Windows println wysłałby \r\n i protokół zależałby od systemu.
        out.print(msg + "\n");
        out.flush();
    }

    /**
     * Czyta komunikaty klienta aż do QUIT albo rozłączenia, potem zgłasza wyjście gracza.
     *
     * @param session sesja, do której trafiają komunikaty
     */
    public void listen(GameSession session) {
        try (socket) {
            String line = in.readLine();
            while (line != null && !Protocol.QUIT.equals(line)) {
                session.handleMessage(this, line);
                line = in.readLine();
            }
        } catch (IOException e) {
            // Zerwane połączenie traktujemy tak samo jak wyjście gracza.
            System.out.println("Player " + color + " disconnected: " + e.getMessage());
        } finally {
            session.playerLeft(this);
        }
    }
}
