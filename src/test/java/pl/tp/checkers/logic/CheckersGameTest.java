package pl.tp.checkers.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;
import pl.tp.checkers.model.Position;

class CheckersGameTest {

    private final CheckersGame game = new CheckersGame(new StandardBoardFactory());

    @Test
    void whiteStarts() {
        assertEquals(Color.WHITE, game.getCurrentPlayer());
        assertFalse(game.isFinished());
    }

    @Test
    void playersTakeTurns() {
        assertTrue(game.makeMove(Color.WHITE, Move.parse("C3-D4")).valid());
        assertEquals(Color.BLACK, game.getCurrentPlayer());
        assertTrue(game.makeMove(Color.BLACK, Move.parse("F6-E5")).valid());
        assertEquals(Color.WHITE, game.getCurrentPlayer());
    }

    @Test
    void rejectsMoveOutOfTurn() {
        final MoveResult result = game.makeMove(Color.BLACK, Move.parse("F6-E5"));
        assertFalse(result.valid());
        assertEquals("Not your turn", result.message());
        assertEquals(Color.WHITE, game.getCurrentPlayer());
    }

    /** Ruchy białych odrzucane na planszy startowej; tura i plansza się nie zmieniają. */
    @ParameterizedTest
    @ValueSource(strings = {
        "F6-E5", // cudzy pion
        "D4-E5", // puste pole startowe
        "B2-C3", // zajęte pole docelowe
        "C3-C4", // jasne pole
        "C3-E5", // skok bez bicia
        "C3-B2", // do tyłu na zajęte pole
    })
    void rejectsIllegalMove(String text) {
        final String before = game.getBoardState();
        assertFalse(game.makeMove(Color.WHITE, Move.parse(text)).valid());
        assertEquals(Color.WHITE, game.getCurrentPlayer());
        assertEquals(before, game.getBoardState());
    }

    @Test
    void captureRemovesOpponentPiece() {
        final Board board = new BoardBuilder().white("C3").black("D4").build();
        final CheckersGame customGame = new CheckersGame(() -> board);
        assertTrue(customGame.makeMove(Color.WHITE, Move.parse("C3-E5")).valid());
        assertTrue(board.getField(Position.parse("D4")).isEmpty());
        assertEquals(Color.WHITE, board.getPiece(Position.parse("E5")).color());
    }

    @Test
    void finishedGameRejectsMoves() {
        game.finish();
        assertTrue(game.isFinished());
        final MoveResult result = game.makeMove(Color.WHITE, Move.parse("C3-D4"));
        assertFalse(result.valid());
        assertEquals("Game is over", result.message());
    }

    @Test
    void boardStateChangesAfterMove() {
        game.makeMove(Color.WHITE, Move.parse("C3-D4"));
        final String state = game.getBoardState();
        assertEquals('.', state.charAt(2 * 8 + 2));
        assertEquals('w', state.charAt(3 * 8 + 3));
    }
}
