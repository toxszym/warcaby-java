package pl.tp.checkers.client;

import java.io.IOException;
import java.net.Socket;
import pl.tp.checkers.protocol.Protocol;

/**
 * Klient konsolowy warcabów: wysyła ruchy wpisane przez gracza i pokazuje odpowiedzi serwera.
 *
 * <p>Klient nie sprawdza ruchów; robi to tylko serwer. Uruchomienie:
 * {@code mvn -q compile exec:java@client -Dexec.args="localhost 58901"}.
 */
public final class CheckersClient {

    private static final String QUIT_COMMAND = "quit";

    private CheckersClient() {
    }

    /**
     * Łączy się z serwerem i przekazuje mu linie wpisane w konsoli.
     *
     * @param args opcjonalnie host i port, domyślnie localhost i {@link Protocol#DEFAULT_PORT}
     * @throws IOException gdy nie da się połączyć z serwerem
     */
    public static void main(String[] args) throws IOException {
        final String host = args.length > 0 ? args[0] : "localhost";
        final int port = args.length > 1 ? Integer.parseInt(args[1]) : Protocol.DEFAULT_PORT;
        try (ServerConnection connection = new ServerConnection(new Socket(host, port))) {
            // Wątek wirtualny jest demonem, więc nie trzyma JVM po wyjściu z pętli.
            Thread.startVirtualThread(() -> connection.listen(new ConsoleView(System.out)));
            String line = IO.readln();
            while (line != null && !connection.isClosed() && forward(connection, line.strip())) {
                line = IO.readln();
            }
        }
    }

    /**
     * Wysyła linię gracza jako ruch albo wyjście z gry.
     *
     * @return false, gdy gracz wpisał quit
     */
    private static boolean forward(ServerConnection connection, String text) {
        if (QUIT_COMMAND.equalsIgnoreCase(text)) {
            connection.send(Protocol.QUIT);
            return false;
        }
        if (!text.isEmpty()) {
            connection.send(Protocol.MOVE + Protocol.SEPARATOR + text);
        }
        return true;
    }
}
