package pl.tp.checkers.server;

import pl.tp.checkers.model.Color;

/**
 * Gracz podłączony do sesji gry.
 *
 * <p>Dependency Inversion: {@link GameSession} zależy od tego interfejsu, a nie od gniazda.
 * Dzięki temu testy używają mocków, a bot z iteracji 2 to kolejna implementacja.
 */
public interface Player {

    /**
     * Zwraca kolor pionów gracza.
     *
     * @return kolor gracza
     */
    Color getColor();

    /**
     * Wysyła graczowi jeden komunikat protokołu.
     *
     * @param msg linia protokołu, np. "TURN WHITE"
     */
    void send(String msg);
}
