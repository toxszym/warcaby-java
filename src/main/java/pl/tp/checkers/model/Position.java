package pl.tp.checkers.model;

/**
 * Pole planszy opisane kolumną i wierszem liczonymi od 0 (A1 to (0, 0)).
 *
 * <p>GRASP Information Expert: pozycja wie, czy leży na planszy i czy jest ciemnym polem.
 *
 * @param col kolumna 0-7 (A-H)
 * @param row wiersz 0-7 (rzędy 1-8)
 */
public record Position(int col, int row) {

    /** Liczba pól w wierszu i kolumnie planszy. */
    public static final int BOARD_SIZE = 8;

    private static final int TEXT_LENGTH = 2;
    private static final char FIRST_COLUMN = 'A';
    private static final char FIRST_ROW = '1';

    /**
     * Zamienia zapis pola, np. "A3" lub "a3", na pozycję.
     *
     * @param text zapis pola
     * @return pozycja na planszy
     * @throws IllegalArgumentException gdy zapis jest niepoprawny albo pole leży poza planszą
     */
    public static Position parse(String text) {
        if (text == null || text.length() != TEXT_LENGTH) {
            throw new IllegalArgumentException("Invalid field: " + text);
        }
        final Position position = new Position(
                Character.toUpperCase(text.charAt(0)) - FIRST_COLUMN,
                text.charAt(1) - FIRST_ROW);
        if (!position.isOnBoard()) {
            throw new IllegalArgumentException("Field outside the board: " + text);
        }
        return position;
    }

    /**
     * Sprawdza, czy pozycja leży na planszy 8x8.
     *
     * @return true, gdy kolumna i wiersz są w zakresie 0-7
     */
    public boolean isOnBoard() {
        return col >= 0 && col < BOARD_SIZE && row >= 0 && row < BOARD_SIZE;
    }

    /**
     * Sprawdza, czy pole jest ciemne. Pole A1 jest ciemne.
     *
     * @return true dla ciemnych pól, na których toczy się gra
     */
    public boolean isDark() {
        return (col + row) % 2 == 0;
    }

    @Override
    public String toString() {
        return String.valueOf((char) (FIRST_COLUMN + col)) + (row + 1);
    }
}
