package pl.tp.checkers.protocol;

/**
 * Słowa kluczowe tekstowego protokołu klient-serwer, opisanego w docs/protocol.md,
 * oraz budowanie i rozbiór komunikatów.
 *
 * <p>GRASP Pure Fabrication: klasa nie istnieje w dziedzinie warcabów, ale trzyma
 * format komunikacji w jednym miejscu, wspólnym dla serwera i klienta.
 */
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

    /**
     * Skleja komunikat ze słowa kluczowego i argumentów.
     *
     * @param parts słowo kluczowe i argumenty, np. "MOVED", "WHITE", "A3-B4"
     * @return linia protokołu, np. "MOVED WHITE A3-B4"
     */
    public static String build(String... parts) {
        return String.join(SEPARATOR, parts);
    }

    /**
     * Zwraca słowo kluczowe komunikatu.
     *
     * @param line linia protokołu, np. "MOVE A3-B4"
     * @return pierwsze słowo, np. "MOVE"
     */
    public static String command(String line) {
        return line.split(SEPARATOR, 2)[0];
    }

    /**
     * Zwraca wszystko po słowie kluczowym.
     *
     * @param line linia protokołu, np. "INVALID Not your turn"
     * @return reszta linii, np. "Not your turn"; pusty napis, gdy brak argumentu
     */
    public static String argument(String line) {
        return line.substring(command(line).length()).strip();
    }
}
