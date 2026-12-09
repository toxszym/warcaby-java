package pl.tp.checkers.logic;

import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Field;
import pl.tp.checkers.model.Piece;
import pl.tp.checkers.model.PieceType;
import pl.tp.checkers.model.Position;

/**
 * Rozstawienie klasyczne (zasada 2): po 12 pionów na ciemnych polach trzech pierwszych
 * rzędów każdego gracza. Białe w rzędach 1-3, czarne w rzędach 6-8.
 */
public class StandardBoardFactory implements BoardFactory {

    private static final int ROWS_PER_PLAYER = 3;
    private static final Piece WHITE_MAN = new Piece(Color.WHITE, PieceType.MAN);
    private static final Piece BLACK_MAN = new Piece(Color.BLACK, PieceType.MAN);

    @Override
    public Board createBoard() {
        final Board board = new Board();
        for (final Field field : board.getFields()) {
            final Piece piece = pieceForRow(field.getPosition().row());
            if (piece != null && field.isDark()) {
                field.setPiece(piece);
            }
        }
        return board;
    }

    private static Piece pieceForRow(int row) {
        if (row < ROWS_PER_PLAYER) {
            return WHITE_MAN;
        }
        if (row >= Position.BOARD_SIZE - ROWS_PER_PLAYER) {
            return BLACK_MAN;
        }
        return null;
    }
}
