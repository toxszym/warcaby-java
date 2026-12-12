package pl.tp.checkers.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;
import pl.tp.checkers.model.Position;

class SingleCaptureRuleTest {

    /** Bicie białym pionem z C3 przez D4 na E5. */
    private static final Move C3_TO_E5 = Move.parse("C3-E5");

    private final SingleCaptureRule rule = new SingleCaptureRule();

    @Test
    void capturesForward() {
        final Board board = new BoardBuilder().white("C3").black("D4").build();
        assertTrue(rule.matches(board, Color.WHITE, C3_TO_E5));
    }

    @Test
    void capturesBackward() {
        final Board board = new BoardBuilder().white("E5").black("D4").build();
        assertTrue(rule.matches(board, Color.WHITE, Move.parse("E5-C3")));
    }

    @Test
    void blackCapturesToo() {
        final Board board = new BoardBuilder().white("D4").black("E5").build();
        assertTrue(rule.matches(board, Color.BLACK, Move.parse("E5-C3")));
    }

    @Test
    void cannotCaptureOwnPiece() {
        final Board board = new BoardBuilder().white("C3", "D4").build();
        assertFalse(rule.matches(board, Color.WHITE, C3_TO_E5));
    }

    @Test
    void cannotJumpOverEmptyField() {
        final Board board = new BoardBuilder().white("C3").build();
        assertFalse(rule.matches(board, Color.WHITE, C3_TO_E5));
    }

    @Test
    void rejectsMovesThatAreNotJumpsByTwo() {
        final Board board = new BoardBuilder().white("C3").black("D4").build();
        assertFalse(rule.matches(board, Color.WHITE, Move.parse("C3-D4")));
        assertFalse(rule.matches(board, Color.WHITE, Move.parse("C3-E3")));
    }

    @Test
    void executeRemovesCapturedPiece() {
        final Board board = new BoardBuilder().white("C3").black("D4").build();
        rule.execute(board, C3_TO_E5);
        assertTrue(board.getField(Position.parse("C3")).isEmpty());
        assertTrue(board.getField(Position.parse("D4")).isEmpty());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("E5")).color());
    }
}
