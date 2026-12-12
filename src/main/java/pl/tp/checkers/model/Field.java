package pl.tp.checkers.model;

/**
 * Jedno pole planszy: pozycja, kolor pola i pion, który na nim stoi (albo brak piona).
 *
 * <p>GRASP Information Expert: pole samo wie, czy jest ciemne i czy jest wolne.
 */
public class Field {

    private final Position position;
    private Piece piece;

    /**
     * Tworzy puste pole na podanej pozycji.
     *
     * @param position pozycja pola na planszy
     */
    public Field(Position position) {
        this.position = position;
    }

    /**
     * Zwraca pozycję pola.
     *
     * @return pozycja pola
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Sprawdza, czy pole jest ciemne. Gra toczy się tylko na ciemnych polach.
     *
     * @return true dla ciemnego pola
     */
    public boolean isDark() {
        return position.isDark();
    }

    /**
     * Sprawdza, czy na polu nie stoi żaden pion.
     *
     * @return true dla wolnego pola
     */
    public boolean isEmpty() {
        return piece == null;
    }

    /**
     * Zwraca pion stojący na polu.
     *
     * @return pion albo null, gdy pole jest wolne
     */
    public Piece getPiece() {
        return piece;
    }

    /**
     * Stawia pion na polu albo zdejmuje go, gdy podano null.
     *
     * @param piece pion albo null
     */
    public void setPiece(Piece piece) {
        this.piece = piece;
    }
}
