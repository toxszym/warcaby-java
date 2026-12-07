package pl.tp.checkers.protocol;

/**
 * Słowa kluczowe tekstowego protokołu klient-serwer, opisanego w docs/protocol.md.
 *
 * <p>GRASP Pure Fabrication: klasa nie istnieje w dziedzinie warcabów, ale trzyma
 * format komunikacji w jednym miejscu, wspólnym dla serwera i klienta.
 */
// Klasa celowo przechowuje tylko stałe protokołu, więc reguła DataClass tu nie pasuje.
@SuppressWarnings("PMD.DataClass")
public final class Protocol {

    /** Domyślny port serwera. */
    public static final int DEFAULT_PORT = 58_901;

    /** Separator słów w komunikacie. */
    public static final String SEPARATOR = " ";

    /** Serwer do klienta: przydzielony kolor, np. "WELCOME WHITE". */
    public static final String WELCOME = "WELCOME";

    /** Serwer do klienta: informacja tekstowa dla gracza. */
    public static final String MESSAGE = "MESSAGE";

    /** Serwer do klienta: obaj gracze są połączeni, gra rusza. */
    public static final String START = "START";

    /** Serwer do klienta: stan planszy, 64 znaki. */
    public static final String BOARD = "BOARD";

    /** Serwer do klienta: czyja tura, np. "TURN BLACK". */
    public static final String TURN = "TURN";

    /** Serwer do klientów: wykonany ruch, np. "MOVED WHITE A3-B4". */
    public static final String MOVED = "MOVED";

    /** Serwer do klienta: ruch odrzucony, z powodem. */
    public static final String INVALID = "INVALID";

    /** Serwer do klienta: przeciwnik się rozłączył. */
    public static final String OPPONENT_LEFT = "OPPONENT_LEFT";

    /** Klient do serwera: ruch, np. "MOVE A3-B4". */
    public static final String MOVE = "MOVE";

    /** Klient do serwera: wyjście z gry. */
    public static final String QUIT = "QUIT";

    private Protocol() {
    }
}
