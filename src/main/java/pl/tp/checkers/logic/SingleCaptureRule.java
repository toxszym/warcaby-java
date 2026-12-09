package pl.tp.checkers.logic;

import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;
import pl.tp.checkers.model.Piece;
import pl.tp.checkers.model.Position;

/**
 * Zasada 4: pion przeskakuje po przekątnej (do przodu lub do tyłu) nad pionem przeciwnika
 * na wolne pole tuż za nim. Zbity pion jest zdejmowany z planszy.
 */
public class SingleCaptureRule implements MoveRule {

    private static final int JUMP = 2;

    @Override
    public boolean matches(Board board, Color player, Move move) {
        final int dx = move.to().col() - move.from().col();
        final int dy = move.to().row() - move.from().row();
        if (Math.abs(dx) != JUMP || Math.abs(dy) != JUMP) {
            return false;
        }
        final Piece jumped = board.getPiece(middle(move));
        return jumped != null && jumped.color() == player.opposite();
    }

    @Override
    public void execute(Board board, Move move) {
        board.movePiece(move.from(), move.to());
        board.removePiece(middle(move));
    }

    private static Position middle(Move move) {
        return new Position(
                (move.from().col() + move.to().col()) / 2,
                (move.from().row() + move.to().row()) / 2);
    }
}
