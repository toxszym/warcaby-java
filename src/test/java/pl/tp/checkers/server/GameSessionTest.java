package pl.tp.checkers.server;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.tp.checkers.logic.Game;
import pl.tp.checkers.logic.MoveResult;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

@ExtendWith(MockitoExtension.class)
class GameSessionTest {

    // Sesja nie interpretuje planszy, więc wystarczy dowolny ciąg.
    private static final String BOARD = "board-state";

    @Mock
    private Game game;
    @Mock
    private Player white;
    @Mock
    private Player black;

    private GameSession session;

    @BeforeEach
    void setUp() {
        session = new GameSession(game, white, black);
    }

    @Test
    void startSendsStartBoardAndTurnToBoth() {
        when(game.getBoardState()).thenReturn(BOARD);
        when(game.getCurrentPlayer()).thenReturn(Color.WHITE);

        session.start();

        for (final Player player : new Player[] {white, black}) {
            verify(player).send("START");
            verify(player).send("BOARD " + BOARD);
            verify(player).send("TURN WHITE");
        }
    }

    @Test
    void validMoveIsBroadcastToBoth() {
        when(white.getColor()).thenReturn(Color.WHITE);
        when(game.makeMove(Color.WHITE, Move.parse("C3-D4"))).thenReturn(MoveResult.success());
        when(game.getBoardState()).thenReturn(BOARD);
        when(game.getCurrentPlayer()).thenReturn(Color.BLACK);

        session.handleMessage(white, "MOVE C3-D4");

        for (final Player player : new Player[] {white, black}) {
            verify(player).send("MOVED WHITE C3-D4");
            verify(player).send("BOARD " + BOARD);
            verify(player).send("TURN BLACK");
        }
    }

    @Test
    void invalidMoveGoesOnlyToAuthor() {
        when(black.getColor()).thenReturn(Color.BLACK);
        when(game.makeMove(Color.BLACK, Move.parse("F6-E5")))
                .thenReturn(MoveResult.invalid("Not your turn"));

        session.handleMessage(black, "MOVE F6-E5");

        verify(black).send("INVALID Not your turn");
        verifyNoInteractions(white);
    }

    @Test
    void badFormatDoesNotReachGame() {
        session.handleMessage(white, "MOVE xyz");

        verify(game, never()).makeMove(any(), any());
        verify(white).send(startsWith("INVALID "));
        verifyNoInteractions(black);
    }

    @Test
    void unknownCommandIsRejected() {
        session.handleMessage(white, "HELLO");

        verify(white).send("INVALID Unknown command");
        verifyNoInteractions(game);
    }

    @Test
    void disconnectNotifiesOpponentAndFinishesGame() {
        session.playerLeft(white);

        verify(black).send("OPPONENT_LEFT");
        verify(game).finish();
    }

    @Test
    void disconnectAfterGameOverSendsNothing() {
        when(game.isFinished()).thenReturn(true);

        session.playerLeft(black);

        verifyNoInteractions(white);
        verify(game, never()).finish();
    }
}
