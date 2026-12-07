package pl.tp.checkers.model;

/**
 * Kolor gracza i jego pionów.
 *
 * <p>GRASP Information Expert: kolor sam wie, w którą stronę planszy idą jego piony
 * i kto jest przeciwnikiem, więc reguły ruchu nie muszą tego sprawdzać ifami.
 */
public enum Color {
    /** Białe: zaczynają, stoją w rzędach 1-3 i idą w górę planszy. */
    WHITE(1),
    /** Czarne: stoją w rzędach 6-8 i idą w dół planszy. */
    BLACK(-1);

    private final int rowStep;

    Color(int rowStep) {
        this.rowStep = rowStep;
    }

    /**
     * Zwraca kolor przeciwnika.
     *
     * @return przeciwny kolor
     */
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /**
     * Zwraca zmianę numeru wiersza przy ruchu do przodu.
     *
     * @return +1 dla białych, -1 dla czarnych
     */
    public int forward() {
        return rowStep;
    }
}
