package pl.tp.checkers.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Field;
import pl.tp.checkers.model.Position;

class StandardBoardFactoryTest {

    /** Plansza startowa: ten sam przykład co w docs/protocol.md. */
    private static final String START_STATE =
            "w.w.w.w..w.w.w.ww.w.w.w..................b.b.b.bb.b.b.b..b.b.b.b";

    private final Board board = new StandardBoardFactory().createBoard();

    @Test
    void matchesProtocolExample() {
        assertEquals(START_STATE, board.toStateString());
    }

    @Test
    void eachPlayerHasTwelvePieces() {
        assertEquals(12L, countPieces(Color.WHITE));
        assertEquals(12L, countPieces(Color.BLACK));
    }

    @Test
    void piecesStandOnlyOnDarkFields() {
        for (final Field field : board.getFields()) {
            assertTrue(field.isEmpty() || field.isDark(), field.getPosition().toString());
        }
    }

    @Test
    void whiteStartsInRowsOneToThreeAndBlackInSixToEight() {
        assertEquals(Color.WHITE, board.getPiece(Position.parse("A1")).color());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("H2")).color());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("G3")).color());
        assertTrue(board.getField(Position.parse("B4")).isEmpty());
        assertTrue(board.getField(Position.parse("A5")).isEmpty());
        assertEquals(Color.BLACK, board.getPiece(Position.parse("B6")).color());
        assertEquals(Color.BLACK, board.getPiece(Position.parse("H8")).color());
    }

    private long countPieces(Color color) {
        return board.getFields().stream()
                .filter(field -> !field.isEmpty() && field.getPiece().color() == color)
                .count();
    }
}
