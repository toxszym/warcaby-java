package pl.tp.checkers.logic;

import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

/**
 * Stan gry (wzorzec State). Od stanu zależy, czy ruch w ogóle może być wykonany
 * i jaki stan będzie następny, więc {@link CheckersGame} nie potrzebuje ifów na tury.
 * W iteracji 2 dojdą stany wygranej i remisu.
 */
interface GameState {

    /**
     * Obsługuje ruch gracza w tym stanie.
     *
     * @param game gra, której stan może zostać zmieniony
     * @param player gracz wysyłający ruch
     * @param move ruch
     * @return wynik ruchu
     */
    MoveResult makeMove(CheckersGame game, Color player, Move move);

    /**
     * Zwraca gracza, który ma ruch (po końcu gry: tego, który miał go jako ostatni).
     *
     * @return kolor gracza
     */
    Color currentPlayer();

    /**
     * Sprawdza, czy gra się skończyła.
     *
     * @return true w stanie końcowym
     */
    boolean isFinished();
}
