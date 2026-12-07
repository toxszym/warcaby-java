package pl.tp.checkers.logic;

import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

/**
 * Fasada gry (wzorzec Facade): jedyne wejście do logiki warcabów.
 *
 * <p>Serwer, a w kolejnych iteracjach GUI i bot, korzystają tylko z tego interfejsu
 * i nie znają planszy ani reguł (Dependency Inversion, niskie sprzężenie).
 * To kontrakt między logiką (osoba A) a siecią (osoba B): zmiany tylko po uzgodnieniu.
 */
public interface Game {

    /**
     * Próbuje wykonać ruch gracza. Wykonuje go tylko wtedy, gdy jest poprawny.
     *
     * @param player kolor gracza, który wysłał ruch
     * @param move ruch do wykonania
     * @return wynik: poprawny albo odrzucony z powodem
     */
    MoveResult makeMove(Color player, Move move);

    /**
     * Zwraca kolor gracza, który ma teraz ruch.
     *
     * @return kolor gracza na ruchu
     */
    Color getCurrentPlayer();

    /**
     * Zwraca stan planszy w formacie komunikatu BOARD (docs/protocol.md).
     *
     * @return 64 znaki: '.' puste pole, 'w' biały pion, 'b' czarny pion
     */
    String getBoardState();

    /** Kończy grę, np. gdy gracz się rozłączył. Kolejne ruchy są odrzucane. */
    void finish();

    /**
     * Sprawdza, czy gra się skończyła.
     *
     * @return true po wywołaniu {@link #finish()}
     */
    boolean isFinished();
}
