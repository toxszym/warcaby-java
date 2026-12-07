package pl.tp.checkers.model;

import java.util.Objects;

/**
 * Ruch z jednego pola na drugie, w zapisie tekstowym "A3-B4".
 *
 * @param from pole startowe
 * @param to pole docelowe
 */
public record Move(Position from, Position to) {

    private static final String SEPARATOR = "-";
    private static final int PARTS = 2;

    /**
     * Tworzy ruch, sprawdzając, że oba pola są podane.
     *
     * @param from pole startowe
     * @param to pole docelowe
     */
    public Move {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }

    /**
     * Zamienia zapis ruchu, np. "A3-B4", na ruch.
     *
     * @param text zapis ruchu
     * @return ruch
     * @throws IllegalArgumentException gdy zapis jest niepoprawny
     */
    public static Move parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Move is empty");
        }
        final String[] parts = text.trim().split(SEPARATOR, -1);
        if (parts.length != PARTS) {
            throw new IllegalArgumentException("Invalid move: " + text + " (expected e.g. A3-B4)");
        }
        return new Move(Position.parse(parts[0].trim()), Position.parse(parts[1].trim()));
    }

    @Override
    public String toString() {
        return from + SEPARATOR + to;
    }
}
