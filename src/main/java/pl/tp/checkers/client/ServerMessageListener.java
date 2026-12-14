package pl.tp.checkers.client;

/**
 * Odbiorca komunikatów od serwera.
 *
 * <p>Observer: {@link ServerConnection} powiadamia słuchacza i nie wie, kto wyświetla komunikaty.
 * Dziś to {@code ConsoleView}, w iteracji 2 GUI zaimplementuje ten sam interfejs.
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
