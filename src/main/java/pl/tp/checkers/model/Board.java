package pl.tp.checkers.model;

import java.util.Arrays;
import java.util.List;

/**
 * Plansza 8x8 złożona z pól. Nie zna zasad gry: tylko przechowuje i przestawia piony.
 * Zasady są w pakiecie logic, dzięki czemu w kolejnych iteracjach można dodawać reguły
 * bez zmieniania planszy.
 *
 * <p>GRASP Information Expert i Creator: plansza tworzy swoje pola i wie, co na nich stoi.
 */
public class Board {

    private static final char EMPTY_SYMBOL = '.';

    private final Field[][] fields = new Field[Position.BOARD_SIZE][Position.BOARD_SIZE];

    /** Tworzy pustą planszę. */
    public Board() {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                fields[row][col] = new Field(new Position(col, row));
            }
        }
    }

    /**
     * Zwraca pole na podanej pozycji.
     *
     * @param position pozycja na planszy
     * @return pole
     */
    public Field getField(Position position) {
        return fields[position.row()][position.col()];
    }

    /**
     * Zwraca wszystkie pola planszy, wiersz po wierszu, zaczynając od A1.
     *
     * @return niemodyfikowalna lista 64 pól
     */
    public List<Field> getFields() {
        return Arrays.stream(fields).flatMap(Arrays::stream).toList();
    }

    /**
     * Zwraca pion na podanej pozycji.
     *
     * @param position pozycja na planszy
     * @return pion albo null, gdy pole jest wolne
     */
    public Piece getPiece(Position position) {
        return getField(position).getPiece();
    }

    /**
     * Stawia pion na podanym polu.
     *
     * @param position pozycja na planszy
     * @param piece pion
     */
    public void placePiece(Position position, Piece piece) {
        getField(position).setPiece(piece);
    }

    /**
     * Zdejmuje pion z podanego pola.
     *
     * @param position pozycja na planszy
     */
    public void removePiece(Position position) {
        getField(position).setPiece(null);
    }

    /**
     * Przestawia pion z jednego pola na drugie.
     *
     * @param from pole startowe
     * @param to pole docelowe
     */
    public void movePiece(Position from, Position to) {
        final Piece piece = getPiece(from);
        removePiece(from);
        placePiece(to, piece);
    }

    /**
     * Zwraca stan planszy w formacie komunikatu BOARD: 64 znaki, indeks wiersz * 8 + kolumna.
     *
     * @return '.' dla wolnego pola, symbol piona dla zajętego
     */
    public String toStateString() {
        final StringBuilder state = new StringBuilder(Position.BOARD_SIZE * Position.BOARD_SIZE);
        for (final Field field : getFields()) {
            state.append(field.isEmpty() ? EMPTY_SYMBOL : field.getPiece().symbol());
        }
        return state.toString();
    }
}
