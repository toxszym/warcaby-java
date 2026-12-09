package pl.tp.checkers.logic;

import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

/** Zasada 3: zwykły pion idzie po przekątnej o jedno pole do przodu. */
public class SimpleMoveRule implements MoveRule {

    @Override
    public boolean matches(Board board, Color player, Move move) {
        final int dx = move.to().col() - move.from().col();
        final int dy = move.to().row() - move.from().row();
        return Math.abs(dx) == 1 && dy == player.forward();
    }

    @Override
    public void execute(Board board, Move move) {
        board.movePiece(move.from(), move.to());
    }
}
