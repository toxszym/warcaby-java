package pl.tp.checkers.client;

/**
 * Odbiorca komunikatów od serwera.
 *
 * <p>Observer: {@link ServerConnection} powiadamia słuchacza i nie wie, kto wyświetla komunikaty.
 * W konsoli robi to {@link ConsoleView}.
 */
public interface ServerMessageListener {

    /**
     * Wywoływana dla każdej linii od serwera.
     *
     * @param line komunikat protokołu, np. "TURN WHITE"
     */
    void onMessage(String line);

    /** Wywoływana raz, gdy serwer zamknie połączenie (nie po wyjściu gracza przez quit). */
    void onConnectionClosed();
}
