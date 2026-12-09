package pl.tp.checkers.logic;

import pl.tp.checkers.model.Board;

/**
 * Tworzy planszę, od której zaczyna się gra (wzorzec Factory Method).
 *
 * <p>Gra nie wie, jak ustawić piony: dostaje fabrykę. Dzięki temu testy mogą podać
 * własny układ, a w kolejnych iteracjach można dodać inne ustawienia bez zmiany gry.
 */
@FunctionalInterface
public interface BoardFactory {

    /**
     * Tworzy nową planszę z rozstawionymi pionami.
     *
     * @return plansza startowa
     */
    Board createBoard();
}
