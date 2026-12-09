package pl.tp.checkers.model;

/**
 * Pion stojący na planszy. Jest niezmienny, więc ten sam obiekt można bezpiecznie
 * postawić na wielu polach.
 *
 * @param color kolor właściciela
 * @param type rodzaj piona
 */
public record Piece(Color color, PieceType type) {

    /**
     * Zwraca znak piona w komunikacie BOARD (docs/protocol.md).
     *
     * @return 'w' dla białego piona, 'b' dla czarnego
     */
    public char symbol() {
        return color == Color.WHITE ? 'w' : 'b';
    }
}
