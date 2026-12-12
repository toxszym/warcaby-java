package pl.tp.checkers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BoardTest {

    private static final Piece WHITE_MAN = new Piece(Color.WHITE, PieceType.MAN);
    private static final Piece BLACK_MAN = new Piece(Color.BLACK, PieceType.MAN);

    private final Board board = new Board();

    @Test
    void newBoardIsEmpty() {
        assertEquals(".".repeat(64), board.toStateString());
    }

    @Test
    void movesPiece() {
        board.placePiece(Position.parse("C3"), WHITE_MAN);
        board.movePiece(Position.parse("C3"), Position.parse("D4"));
        assertTrue(board.getField(Position.parse("C3")).isEmpty());
        assertEquals(WHITE_MAN, board.getPiece(Position.parse("D4")));
    }

    @Test
    void removesPiece() {
        board.placePiece(Position.parse("D4"), BLACK_MAN);
        board.removePiece(Position.parse("D4"));
        assertNull(board.getPiece(Position.parse("D4")));
    }

    @Test
    void hasSixtyFourFieldsStartingFromA1() {
        assertEquals(64, board.getFields().size());
        assertEquals(Position.parse("A1"), board.getFields().get(0).getPosition());
    }

    @Test
    void stateStringStartsFromA1() {
        board.placePiece(Position.parse("A1"), WHITE_MAN);
        board.placePiece(Position.parse("H8"), BLACK_MAN);
        final String state = board.toStateString();
        assertEquals('w', state.charAt(0));
        assertEquals('b', state.charAt(63));
    }
}
