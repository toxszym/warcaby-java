package pl.tp.checkers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BoardRendererTest {

    // Plansza startowa z docs/protocol.md, ta sama, którą testuje Board.toStateString().
    private static final String START =
            "w.w.w.w..w.w.w.ww.w.w.w..................b.b.b.bb.b.b.b..b.b.b.b";

    @Test
    void rendersStartingBoardWithLabels() {
        final String expected =
                """
                  A B C D E F G H
                8   b   b   b   b 8
                7 b   b   b   b   7
                6   b   b   b   b 6
                5 .   .   .   .   5
                4   .   .   .   . 4
                3 w   w   w   w   3
                2   w   w   w   w 2
                1 w   w   w   w   1
                  A B C D E F G H
                """;

        assertEquals(expected, BoardRenderer.render(START));
    }

    @Test
    void rejectsWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> BoardRenderer.render("w.w"));
    }
}
