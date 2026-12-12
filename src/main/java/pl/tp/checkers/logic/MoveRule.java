package pl.tp.checkers.logic;

import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

/**
 * Jeden rodzaj ruchu (wzorzec Strategy).
 *
 * <p>Gra trzyma listę reguł i szuka pierwszej, która pasuje do ruchu. Nowy rodzaj ruchu
 * (np. ruch damki w iteracji 2) to nowa klasa, bez zmian w planszy i w pozostałych regułach.
 * Reguła dostaje ruch już po wspólnych sprawdzeniach w {@link CheckersGame}: na polu
 * startowym stoi pion gracza, a pole docelowe jest ciemne i wolne.
 */
public interface MoveRule {

    /**
     * Sprawdza, czy ruch jest zgodny z tą regułą.
     *
     * @param board plansza przed ruchem
     * @param player gracz wykonujący ruch
     * @param move ruch
     * @return true, gdy reguła pozwala na ten ruch
     */
    boolean matches(Board board, Color player, Move move);

    /**
     * Wykonuje ruch na planszy. Wywoływane tylko wtedy, gdy {@link #matches} zwróciło true.
     *
     * @param board plansza
     * @param move ruch
     */
    void execute(Board board, Move move);
}
