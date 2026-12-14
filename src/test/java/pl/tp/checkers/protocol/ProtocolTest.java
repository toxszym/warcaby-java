package pl.tp.checkers.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ProtocolTest {

    // Plansza startowa z docs/protocol.md.
    private static final String START_BOARD =
            "w.w.w.w..w.w.w.ww.w.w.w..................b.b.b.bb.b.b.b..b.b.b.b";

    @Test
    void buildJoinsPartsWithSpaces() {
        assertEquals("MOVED WHITE A3-B4", Protocol.build(Protocol.MOVED, "WHITE", "A3-B4"));
    }

    @Test
    void buildWithoutArgumentsIsJustTheKeyword() {
        assertEquals(Protocol.START, Protocol.build(Protocol.START));
    }

    @Test
    void commandIsTheFirstWord() {
        assertEquals(Protocol.MOVE, Protocol.command("MOVE A3-B4"));
        assertEquals(Protocol.START, Protocol.command(Protocol.START));
    }

    @Test
    void argumentIsTheRestOfTheLine() {
        assertEquals("A3-B4", Protocol.argument("MOVE A3-B4"));
        assertEquals("Not your turn", Protocol.argument("INVALID Not your turn"));
    }

    @Test
    void argumentIsEmptyWhenMissing() {
        assertEquals("", Protocol.argument(Protocol.START));
    }

    @Test
    void parsingReversesBuilding() {
        final String line = Protocol.build(Protocol.BOARD, START_BOARD);

        assertEquals(Protocol.BOARD, Protocol.command(line));
        assertEquals(START_BOARD, Protocol.argument(line));
    }
}
