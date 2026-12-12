package pl.tp.checkers.server;

import pl.tp.checkers.logic.Game;
import pl.tp.checkers.logic.MoveResult;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Move;

/**
 * Zaślepka gry: pozwala uruchomić serwer, zanim powstanie {@code CheckersGame}.
 *
 * <p>Przyjmuje każdy ruch gracza na turze i zmienia turę; plansza się nie zmienia.
 */
// shortcut: stub bez reguł, do podmiany na CheckersGame w etapie 2 (potem usunąć).
public class FakeGame implements Game {

    private static final String START_BOARD = "w.w.w.w." + ".w.w.w.w" + "w.w.w.w."
            + "........" + "........"
            + ".b.b.b.b" + "b.b.b.b." + ".b.b.b.b";

    private Color current = Color.WHITE;
    private boolean finished;

    @Override
    public MoveResult makeMove(Color player, Move move) {
        if (finished) {
            return MoveResult.invalid("Game is over");
        }
        if (player != current) {
            return MoveResult.invalid("Not your turn");
        }
        current = current.opposite();
        return MoveResult.success();
    }

    @Override
    public Color getCurrentPlayer() {
        return current;
    }

    @Override
    public String getBoardState() {
        return START_BOARD;
    }

    @Override
    public void finish() {
        finished = true;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }
}
