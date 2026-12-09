package pl.tp.checkers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MoveTest {

    @Test
    void parsesMove() {
        final Move move = Move.parse("A3-B4");
        assertEquals(Position.parse("A3"), move.from());
        assertEquals(Position.parse("B4"), move.to());
    }

    @Test
    void ignoresSpacesAndLetterCase() {
        assertEquals(Move.parse("C3-D4"), Move.parse(" c3 - d4 "));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A3", "A3B4", "A3-", "-B4", "A3-B4-C5", "A9-B4"})
    void rejectsInvalidText(String text) {
        assertThrows(IllegalArgumentException.class, () -> Move.parse(text));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> Move.parse(null));
    }

    @Test
    void printsInBoardNotation() {
        assertEquals("A3-B4", Move.parse("a3-b4").toString());
    }
}
