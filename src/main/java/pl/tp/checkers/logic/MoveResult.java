package pl.tp.checkers.logic;

/**
 * Wynik próby wykonania ruchu.
 *
 * @param valid czy ruch został wykonany
 * @param message powód odrzucenia albo "OK"
 */
public record MoveResult(boolean valid, String message) {

    private static final String OK_MESSAGE = "OK";

    /**
     * Tworzy wynik poprawnego ruchu.
     *
     * @return wynik oznaczający wykonany ruch
     */
    public static MoveResult success() {
        return new MoveResult(true, OK_MESSAGE);
    }

    /**
     * Tworzy wynik odrzuconego ruchu.
     *
     * @param reason powód odrzucenia, wysyłany graczowi w komunikacie INVALID
     * @return wynik oznaczający odrzucony ruch
     */
    public static MoveResult invalid(String reason) {
        return new MoveResult(false, reason);
    }
}
