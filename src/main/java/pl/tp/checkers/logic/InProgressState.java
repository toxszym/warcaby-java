package pl.tp.checkers.logic;

import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

/**
 * Gra trwa i ruch ma gracz {@code currentPlayer}. Po poprawnym ruchu tura przechodzi
 * na przeciwnika (zasada 2: gracze wykonują ruchy na przemian).
 *
 * @param currentPlayer gracz, który ma ruch
 */
record InProgressState(Color currentPlayer) implements GameState {

    @Override
    public MoveResult makeMove(CheckersGame game, Color player, Move move) {
        if (player != currentPlayer) {
            return MoveResult.invalid("Not your turn");
        }
        final MoveResult result = game.applyMove(player, move);
        if (result.valid()) {
            game.setState(new InProgressState(currentPlayer.opposite()));
        }
        return result;
    }

    @Override
    public boolean isFinished() {
        return false;
    }
}
