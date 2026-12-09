package pl.tp.checkers.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;
import pl.tp.checkers.model.Position;

class SimpleMoveRuleTest {

    private final SimpleMoveRule rule = new SimpleMoveRule();
    private final Board board = new BoardBuilder().white("C3").black("D6").build();

    @Test
    void whiteMovesUpDiagonally() {
        assertTrue(rule.matches(board, Color.WHITE, Move.parse("C3-D4")));
        assertTrue(rule.matches(board, Color.WHITE, Move.parse("C3-B4")));
    }

    @Test
    void blackMovesDownDiagonally() {
        assertTrue(rule.matches(board, Color.BLACK, Move.parse("D6-C5")));
        assertTrue(rule.matches(board, Color.BLACK, Move.parse("D6-E5")));
    }

    @Test
    void rejectsMoveBackwards() {
        assertFalse(rule.matches(board, Color.WHITE, Move.parse("C3-D2")));
        assertFalse(rule.matches(board, Color.BLACK, Move.parse("D6-E7")));
    }

    @Test
    void rejectsMoveStraightOrSideways() {
        assertFalse(rule.matches(board, Color.WHITE, Move.parse("C3-C4")));
        assertFalse(rule.matches(board, Color.WHITE, Move.parse("C3-D3")));
    }

    @Test
    void rejectsJumpOverEmptyField() {
        assertFalse(rule.matches(board, Color.WHITE, Move.parse("C3-E5")));
    }

    @Test
    void executeMovesPiece() {
        rule.execute(board, Move.parse("C3-D4"));
        assertTrue(board.getField(Position.parse("C3")).isEmpty());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("D4")).color());
    }
}
