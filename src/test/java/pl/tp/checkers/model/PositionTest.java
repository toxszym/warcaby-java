package pl.tp.checkers.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PositionTest {

    @Test
    void parsesCornerFields() {
        assertEquals(new Position(0, 0), Position.parse("A1"));
        assertEquals(new Position(7, 7), Position.parse("H8"));
    }

    @Test
    void acceptsLowerCaseLetter() {
        assertEquals(new Position(2, 2), Position.parse("c3"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "A10", "I1", "A0", "A9", "3A"})
    void rejectsInvalidText(String text) {
        assertThrows(IllegalArgumentException.class, () -> Position.parse(text));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> Position.parse(null));
    }

    @Test
    void a1IsDarkAndB1IsLight() {
        assertTrue(Position.parse("A1").isDark());
        assertFalse(Position.parse("B1").isDark());
    }

    @Test
    void detectsPositionOutsideBoard() {
        assertTrue(new Position(7, 0).isOnBoard());
        assertFalse(new Position(8, 0).isOnBoard());
        assertFalse(new Position(0, -1).isOnBoard());
    }

    @Test
    void printsInBoardNotation() {
        assertEquals("D4", new Position(3, 3).toString());
    }
}
