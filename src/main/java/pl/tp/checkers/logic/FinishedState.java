package pl.tp.checkers.logic;

import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

/**
 * Gra zakończona (w iteracji 1: gdy gracz się rozłączył). Każdy ruch jest odrzucany.
 *
 * @param currentPlayer gracz, który miał ruch w chwili zakończenia gry
 */
record FinishedState(Color currentPlayer) implements GameState {

    @Override
    public MoveResult makeMove(CheckersGame game, Color player, Move move) {
        return MoveResult.invalid("Game is over");
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
