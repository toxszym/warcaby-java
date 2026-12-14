package pl.tp.checkers.client;

import pl.tp.checkers.model.Position;

/**
 * Zamienia stan planszy z komunikatu BOARD na tekst do wypisania w konsoli.
 *
 * <p>GRASP Pure Fabrication: rysowanie nie należy do dziedziny gry, więc dostaje osobną klasę,
 * którą łatwo przetestować bez gniazd i konsoli.
 */
public final class BoardRenderer {

    private static final int SIZE = Position.BOARD_SIZE;
    private static final String COLUMNS = "  A B C D E F G H\n";
    private static final char LIGHT_FIELD = ' ';
    // Dwa wiersze opisu kolumn i 8 wierszy planszy po 20 znaków ("8 " + 8 pól po 2 + " 8\n").
    private static final int TEXT_LENGTH = 2 * COLUMNS.length() + SIZE * 20;

    private BoardRenderer() {
    }

    /**
     * Rysuje planszę: rząd 8 na górze, opis kolumn A-H i rzędów 1-8 dookoła.
     *
     * <p>Ciemne pola pokazują znak ze stanu ('.', 'w', 'b'), jasne pola są puste.
     *
     * @param state 64 znaki, indeks {@code wiersz * 8 + kolumna}, wiersz 0 to rząd 1
     * @return plansza jako tekst zakończony znakiem nowej linii
     * @throws IllegalArgumentException gdy stan nie ma 64 znaków
     */
    public static String render(String state) {
        if (state.length() != SIZE * SIZE) {
            throw new IllegalArgumentException("Board state must have 64 characters: " + state);
        }
        final StringBuilder text = new StringBuilder(TEXT_LENGTH).append(COLUMNS);
        for (int row = SIZE - 1; row >= 0; row--) {
            text.append(row + 1);
            for (int col = 0; col < SIZE; col++) {
                // Ta sama reguła co Position.isDark(); PMD (AvoidInstantiatingObjectsInLoops)
                // nie pozwala tworzyć Position w pętli, a Position jest w pakiecie osoby A.
                final boolean dark = (col + row) % 2 == 0;
                text.append(' ').append(dark ? state.charAt(row * SIZE + col) : LIGHT_FIELD);
            }
            text.append(' ').append(row + 1).append('\n');
        }
        return text.append(COLUMNS).toString();
    }
}
