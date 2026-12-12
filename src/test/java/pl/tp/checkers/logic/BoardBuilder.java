package pl.tp.checkers.logic;

import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Piece;
import pl.tp.checkers.model.PieceType;
import pl.tp.checkers.model.Position;

/**
 * Buduje planszę z dowolnym układem pionów do testów (wzorzec Builder).
 *
 * <p>Przykład: {@code new BoardBuilder().white("C3").black("D4").build()}.
 */
class BoardBuilder {

    private final Board board = new Board();

    /* default */ BoardBuilder white(String... fields) {
        return place(Color.WHITE, fields);
    }

    /* default */ BoardBuilder black(String... fields) {
        return place(Color.BLACK, fields);
    }

    /* default */ Board build() {
        return board;
    }

    private BoardBuilder place(Color color, String... fields) {
        final Piece piece = new Piece(color, PieceType.MAN);
        for (final String field : fields) {
            board.placePiece(Position.parse(field), piece);
        }
        return this;
    }
}
