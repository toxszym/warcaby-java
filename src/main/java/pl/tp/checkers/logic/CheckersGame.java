package pl.tp.checkers.logic;

import java.util.List;
import pl.tp.checkers.model.Board;
import pl.tp.checkers.model.Color;
import pl.tp.checkers.model.Field;
import pl.tp.checkers.model.Move;
import pl.tp.checkers.model.Piece;

/**
 * Gra w warcaby: implementacja fasady {@link Game} (wzorzec Facade).
 *
 * <p>Spina planszę, stan gry (State) i listę reguł ruchu (Strategy). Serwer widzi tylko
 * interfejs {@link Game}. GRASP Controller: wszystkie ruchy przechodzą przez tę klasę.
 */
public class CheckersGame implements Game {

    private final Board board;
    private final List<MoveRule> rules = List.of(new SimpleMoveRule(), new SingleCaptureRule());
    private GameState state = new InProgressState(Color.WHITE);

    /**
     * Tworzy grę. Zaczynają białe (zasada 2).
     *
     * @param boardFactory fabryka planszy startowej
     */
    public CheckersGame(BoardFactory boardFactory) {
        this.board = boardFactory.createBoard();
    }

    @Override
    public MoveResult makeMove(Color player, Move move) {
        return state.makeMove(this, player, move);
    }

    @Override
    public Color getCurrentPlayer() {
        return state.currentPlayer();
    }

    @Override
    public String getBoardState() {
        return board.toStateString();
    }

    @Override
    public void finish() {
        state = new FinishedState(state.currentPlayer());
    }

    @Override
    public boolean isFinished() {
        return state.isFinished();
    }

    /**
     * Sprawdza ruch i wykonuje go, jeśli jest poprawny. Wywoływane przez stan gry,
     * gdy jest tura gracza.
     *
     * @param player gracz wykonujący ruch
     * @param move ruch
     * @return wynik ruchu
     */
    /* default */ MoveResult applyMove(Color player, Move move) {
        if (!move.from().isOnBoard() || !move.to().isOnBoard()) {
            return MoveResult.invalid("Field outside the board");
        }
        final Piece piece = board.getPiece(move.from());
        if (piece == null || piece.color() != player) {
            return MoveResult.invalid("No own piece on " + move.from());
        }
        final Field target = board.getField(move.to());
        if (!target.isDark()) {
            return MoveResult.invalid("Pieces move only on dark fields");
        }
        if (!target.isEmpty()) {
            return MoveResult.invalid("Field " + move.to() + " is occupied");
        }
        for (final MoveRule rule : rules) {
            if (rule.matches(board, player, move)) {
                rule.execute(board, move);
                return MoveResult.success();
            }
        }
        return MoveResult.invalid("Illegal move " + move);
    }

    /**
     * Zmienia stan gry. Wywoływane przez stany przy przejściu do następnego.
     *
     * @param newState nowy stan
     */
    /* default */ void setState(GameState newState) {
        this.state = newState;
    }
}
