# Plan: Warcaby, iteracja 1 (lista 4), praca w parze

## Co dokładnie trzeba zrobić

Lista mówi „tylko takie!!”, więc robimy tylko to:

| Robimy | Nie robimy (to iteracja 2 i 3) |
|---|---|
| Klient–serwer na gniazdach, walidacja ruchów tylko na serwerze | GUI, bot, baza danych |
| Klient łączy się z serwerem i dołącza do gry z drugim graczem | Przymus bicia, bicie wielokrotne |
| Konsola: wpisujesz `A3-B4`, serwer sprawdza ruch i rozsyła go obu klientom | Damki, promocja |
| Model obiektowy (Board, Field, Piece…) | Wykrywanie wygranej i remisu (zasada 9) |
| Zasady 1–4: rozstawienie, tury na przemian, ruch pionem o 1 pole do przodu, pojedyncze bicie do przodu i do tyłu | Poddanie się |
| UML, Maven, testy jednostkowe, PMD/Checkstyle, git, README z instrukcją uruchomienia | |

Jedna minimalna rzecz ponad listę: gdy przeciwnik się rozłączy, drugi gracz dostaje komunikat
i gra się kończy. Bez tego wątek serwera się wysypie.

**Ustalenia:**
- Pole A1 jest ciemne (ciemne pola to te, gdzie `(kolumna + wiersz)` jest parzyste, licząc od 0).
- Białe stoją w rzędach 1–3, idą w górę i zaczynają. Czarne stoją w rzędach 6–8.
- Bicie zapisujemy jako skok o 2 pola, np. `C3-E5`. Serwer sam zgaduje, który pion jest zbijany.

## Architektura i uzasadnienie wzorców

```
pl.tp.checkers
├── model     Color, Position, Move, Piece, PieceType, Field, Board          (A)
├── logic     Game «interface», CheckersGame, MoveResult, GameState + stany,
│             MoveRule + reguły, BoardFactory, StandardBoardFactory          (A)
├── protocol  Protocol (stałe + budowanie/parsowanie komunikatów)            (B)
├── server    CheckersServer, GameSession, Player «interface», SocketPlayer  (B)
└── client    CheckersClient, ServerConnection, ServerMessageListener,
              ConsoleView, BoardRenderer                                     (B)
```

Każdy wzorzec ma swoje uzasadnienie. Warto je wpisać w komentarzach w kodzie, jak przy GRASP na liście 2:

| Wzorzec / zasada | Gdzie | Uzasadnienie |
|---|---|---|
| **Facade** | `Game` / `CheckersGame` | Serwer woła jedną metodę `makeMove()` i nie zna planszy ani reguł. Później GUI i bot użyją tej samej fasady. |
| **State** | `GameState`: `InProgressState(Color)`, `FinishedState` | Kolejność tur i blokowanie ruchów po końcu gry bez `if`-ów. W iteracji 2 dojdą stany wygranej i remisu. |
| **Strategy** (reguły) | `MoveRule`: `SimpleMoveRule`, `SingleCaptureRule` | W iteracji 2 dodajemy `KingMoveRule` i `MultiCaptureRule` bez ruszania planszy. To wprost wymaganie „bez przepisywania logiki planszy”. |
| **Factory Method** | `BoardFactory` → `StandardBoardFactory` | Tworzenie planszy startowej w jednym miejscu, łatwo podmienić. |
| **Builder** | `BoardBuilder` (w testach) | Testy potrzebują własnych układów, np. `new BoardBuilder().white("C3").black("D4").build()`. |
| **Observer** | `ServerMessageListener` ← `ConsoleView` | Połączenie nie wie, kto wyświetla. W iteracji 2 `GuiView` implementuje ten sam listener. |
| **Dependency Inversion** | `GameSession` zależy od interfejsów `Game` i `Player` | Bot (iteracja 2) to po prostu kolejna implementacja `Player`. Testy serwera używają Mockito zamiast prawdziwych gniazd. |
| **GRASP** | Information Expert: `Board` zna pola, `Position.isDark()`. Controller: `GameSession`. Pure Fabrication: `Protocol`, `BoardRenderer`. | Jak na liście 2. |

Singleton, Adapter, Composite i Decorator świadomie pomijamy, bo tu nie mają uzasadnienia.
Na obronie można powiedzieć, że Decorator (`LoggingGame implements Game`) da się dołożyć
w iteracji 3 do zapisu do bazy danych.

## Protokół (tekstowy, jedna linia = jeden komunikat)

Wzorowany na przykładzie TicTacToe ze strony podlinkowanej w treści. Kopia: `docs/protocol.md`.

| Kierunek | Komunikat | Znaczenie |
|---|---|---|
| S→K | `WELCOME WHITE` | Przydzielony kolor |
| S→K | `MESSAGE <tekst>` | Np. „Czekam na przeciwnika” |
| S→K | `START` | Obaj gracze są, gra rusza |
| S→K | `BOARD <64 znaki>` | Stan planszy |
| S→K | `TURN BLACK` | Czyja tura |
| S→K | `MOVED WHITE A3-B4` | Rozesłany poprawny ruch (do obu) |
| S→K | `INVALID <powód>` | Tylko do gracza, który się pomylił |
| S→K | `OPPONENT_LEFT` | Przeciwnik się rozłączył |
| K→S | `MOVE A3-B4` | Ruch |
| K→S | `QUIT` | Wyjście |

**Format `BOARD`:** 64 znaki, indeks `wiersz*8 + kolumna`, wiersz 0 to rząd „1”.
Znaki: `.` puste pole, `w` biały pion, `b` czarny pion. Później dojdą `W` i `B` dla damek,
więc format jest gotowy na iterację 2.

## Etap 0: kontrakt, robicie go razem (~1–1,5 h, jedno spotkanie)

To jedyny moment, w którym się synchronizujecie. Po nim nikt na nikogo nie czeka.
Każdy commituje swoją część, żeby historia gita była równa.
Kolejność: najpierw commit A (rekordy), potem B, bo interfejs `Game` używa `Color` i `Move`.

Szkielet projektu (pom, konfiguracja Checkstyle/PMD, pakiety, README, docs) już jest.

**Osoba A commituje:**
- `git init`, pierwszy commit szkieletu, repo na GitHubie, dodanie partnera
- `model/Color`: `WHITE`, `BLACK`, `opposite()`, `forward()` (białe +1, czarne −1)
- `model/Position`: `record (int col, int row)`, `parse("A3")`, `isOnBoard()`, `isDark()`, `toString()`
- `model/Move`: `record (Position from, Position to)`, `parse("A3-B4")`, przy złym formacie rzuca `IllegalArgumentException`

**Osoba B commituje:**
- `logic/Game` (interfejs, czyli główny kontrakt między wami):
  ```java
  public interface Game {
      MoveResult makeMove(Color player, Move move);
      Color getCurrentPlayer();
      String getBoardState();   // 64 znaki wg formatu powyżej
      void finish();            // np. gdy ktoś wyszedł
      boolean isFinished();
  }
  ```
- `logic/MoveResult`: `record (boolean valid, String message)` z `success()` i `invalid(String)`
- `protocol/Protocol`: stałe komunikatów z tabeli
- uzupełnienie `docs/protocol.md`

**Razem:** ustalacie szkic diagramu klas. Potem każdy rozwija swoją część w osobnym pliku:
A w `docs/diagram-klas-logika.md`, B w `docs/diagram-klas-siec.md` (dwa pliki, więc zero konfliktów).

Na gałęzie: `main` chroniony, każdy pracuje na `feat/...` i wrzuca PR-y, które przegląda
druga osoba. Commity małe i częste, bo historia jest podstawą oceny.

## Kto jakie pliki zmienia (żeby nie było konfliktów)

| Pliki | Właściciel | Zasada |
|---|---|---|
| `model/*`, `logic/*`, testy do nich, `docs/diagram-stanow.md`, `docs/diagram-klas-logika.md` | A | Tylko A |
| `protocol/*`, `server/*`, `client/*`, testy do nich, `docs/diagram-sekwencji.md`, `docs/diagram-klas-siec.md`, `README.md` | B | Tylko B |
| Kontrakt: `logic/Game`, `logic/MoveResult`, `model/Color`, `model/Position`, `model/Move`, `docs/protocol.md` | wspólne | Zmiana tylko po uzgodnieniu, w osobnym PR-ze, review drugiej osoby |
| `pom.xml`, `config/*` | wspólne | Jak wyżej. Wyłączenie reguły PMD/Checkstyle dotyczy obojga. |
| `docs/diagram-klas.md` | A | Dopiero w etapie 3 |

Jedyne miejsce, gdzie kod A i B musi do siebie pasować bez wspólnego pliku, to format `BOARD`.
A go generuje (`Board.toStateString()`), a B go rysuje (`BoardRenderer`). Oboje testujecie
swoją klasę na **tym samym** przykładowym ciągu z `docs/protocol.md` (plansza startowa),
dzięki czemu integracja nie przyniesie niespodzianki.

## Etap 1: praca równoległa

### Osoba A: model i logika gry (czysta Java, zero sieci)

1. **Model**
   - `PieceType { MAN }`, w iteracji 2 dojdzie `KING`
   - `Piece(Color, PieceType)`
   - `Field(Position, boolean dark, Piece piece)`: `isEmpty()`, `getPiece()`, `setPiece()`
   - `Board`: `Field[8][8]`, `getField(Position)`, `getPiece(Position)`, `placePiece`,
     `removePiece`, `movePiece(from, to)`, `toStateString()` (format `BOARD`)
2. **`BoardFactory` + `StandardBoardFactory`**: 12 białych na ciemnych polach rzędów 1–3,
   12 czarnych w rzędach 6–8.
3. **Reguły (Strategy)**: `MoveRule { boolean matches(Board, Color, Move); void execute(Board, Move); }`
   - **`SimpleMoveRule`**: `|dx| = 1`, `dy = color.forward()`.
   - **`SingleCaptureRule`**: `|dx| = |dy| = 2` w dowolnym kierunku, na środku stoi pion
     przeciwnika. Po wykonaniu środkowy pion zostaje usunięty.
4. **Wspólne sprawdzenia** (raz, przed regułami w `CheckersGame`). Każde kończy się
   `MoveResult.invalid(...)` z czytelnym powodem:
   - obie pozycje są na planszy
   - pole docelowe jest ciemne i puste
   - na `from` stoi pion gracza
5. **State**:
   - `GameState { MoveResult makeMove(CheckersGame ctx, Color player, Move move); }`
   - `InProgressState(Color current)`: zła tura daje `invalid("Not your turn")`. Po poprawnym
     ruchu kontekst przechodzi do `InProgressState(current.opposite())`.
   - `FinishedState`: każdy ruch daje `invalid("Game is over")`.
6. **`CheckersGame implements Game`** (Facade): spina planszę, listę reguł i stan.
7. **Testy (JUnit)**
   - `PositionTest`, `MoveTest`: parsowanie, złe formaty
   - `StandardBoardFactoryTest`: 12+12 pionów, tylko na ciemnych polach, właściwe rzędy
   - `SimpleMoveRuleTest`: do przodu OK; do tyłu, w bok, o 2 pola bez bicia i na zajęte pole odrzucone
   - `SingleCaptureRuleTest`: bicie do przodu i do tyłu działa, pion znika; bicie własnego,
     przeskok nad pustym i lądowanie na zajętym odrzucone
   - `CheckersGameTest`: zaczynają białe, tury się zmieniają, ruch nie w swojej turze i ruch
     cudzym pionem odrzucone, po `finish()` ruchy odrzucone
   - `BoardBuilder` (w `src/test`) do własnych układów
8. **UML**: diagram maszyny stanów gry (`docs/diagram-stanow.md`) i diagram klas `model` i `logic`
   w `docs/diagram-klas-logika.md`.

### Osoba B: sieć, protokół i klient konsolowy

1. **Serwer**
   - `Player` (interfejs): `Color getColor()`, `void send(String msg)`
   - `SocketPlayer implements Player`: metoda `listen(session)` czyta linie z gniazda i przekazuje
     je do `GameSession`. Po `QUIT` albo rozłączeniu woła `session.playerLeft(this)`.
   - `GameSession`: trzyma `Game` i dwóch graczy. Logika:
     - `start()` wysyła `START`, `BOARD` i `TURN WHITE`
     - `handleMessage(player, line)`, cała treść pod blokadą `ReentrantLock` w prywatnym polu
       `lock` (oba wątki graczy wołają tę metodę; PMD 7 odrzuca `synchronized` zarówno na poziomie
       metody, jak i w bloku):
       - zły format daje `INVALID`
       - jeśli ruch jest poprawny, do obu idzie `MOVED`, `BOARD` i `TURN`
       - jeśli nie, `INVALID` idzie tylko do autora ruchu
     - `playerLeft()` wysyła `OPPONENT_LEFT` drugiemu graczowi i woła `game.finish()`
   - `CheckersServer` (main): `ServerSocket` na porcie, np. 58901, i pętla, która paruje
     połączenia po dwa (pierwszy WHITE, drugi BLACK). Każda para dostaje własną `GameSession`,
     wątki idą z `ExecutorService`, jak w przykładzie TicTacToe.
2. **Klient**
   - `ServerConnection`: gniazdo, `send(String)`, wątek czytający, który powiadamia
     `ServerMessageListener` (Observer)
   - `ConsoleView implements ServerMessageListener`: wypisuje komunikaty i przy `BOARD` rysuje
     planszę z opisem A–H i 1–8
   - `BoardRenderer`: zamienia 64 znaki na tekst planszy (osobna klasa, łatwa do testowania).
     Pola jasne rysuje inaczej niż puste ciemne (zasada 1); kolor pola wynika z `(kolumna + wiersz) % 2`.
   - `CheckersClient` (main, argumenty `host port`): wątek główny czyta stdin i wysyła
     `MOVE <linia>` albo `QUIT`. Klient nie waliduje ruchów, robi to tylko serwer.
3. **Zanim A skończy:** serwer działa ze **stubem** `server/FakeGame implements Game` (w pakiecie B), który przyjmuje
   każdy ruch i zmienia turę. Dzięki temu B testuje dwa terminale od pierwszego dnia i na nic nie czeka.
4. **Testy**
   - `GameSessionTest` (Mockito: mock `Game` i dwa mocki `Player`):
     - poprawny ruch powoduje `verify` wysłania `MOVED` do obu graczy
     - błędny ruch to `INVALID` tylko u autora
     - rozłączenie to `OPPONENT_LEFT` i `finish()`
     - zły format w ogóle nie woła `game.makeMove`
   - `BoardRendererTest`: znany ciąg daje oczekiwany tekst
   - `ProtocolTest`: budowanie i parsowanie komunikatów
5. **UML**: diagram sekwencji „gracz wysyła ruch” (Klient → SocketPlayer → GameSession → Game →
   broadcast) w `docs/diagram-sekwencji.md` i diagram klas `server` i `client`
   w `docs/diagram-klas-siec.md`.

## Etap 2: integracja (~1 h)

1. **Osoba B** (bo to jej kod): w `CheckersServer` podmieniacie `new FakeGame()` na
   `new CheckersGame(new StandardBoardFactory())`. Dzięki interfejsowi to jedna linia.
   `FakeGame` usuwacie albo przenosicie do testów.
2. **Osoba A** robi ręczny test i robi review PR-a z kroku 1. Uruchamia serwer i dwa klienty
   w trzech terminalach. Scenariusz:
   - `C3-D4` jako czarne → odrzucone, bo nie ich tura
   - `C3-D4` jako białe → OK
   - `F6-E5` jako czarne → OK
   - `D4-F6` jako białe → bicie
   - próby ruchu do tyłu i na jasne pole → odrzucone
   - zamknięcie klienta → u drugiego pojawia się `OPPONENT_LEFT`

   Błędy w regułach poprawia A, błędy w sieci i kliencie poprawia B.
3. `mvn verify` (testy + Checkstyle + PMD): każdy poprawia ostrzeżenia we własnych plikach.

## Etap 3: domknięcie

- **A:** scala oba diagramy klas w jeden aktualny `docs/diagram-klas.md` (zgodny z kodem).
- **B:** uzupełnia README (format ruchów, opis protokołu, przykładowa rozgrywka).
- **Razem:** `mvn verify` na zielono, link do GitHuba na ePortal, każdy umie omówić cały kod,
  nie tylko swoją połowę.

## Podział w skrócie

| | Osoba A | Osoba B |
|---|---|---|
| Etap 0 | git/GitHub, `Color`, `Position`, `Move` | `Game`, `MoveResult`, `Protocol`, docs |
| Kod | model, reguły, stany, fabryka, `CheckersGame` | serwer, sesja, gracz, klient, widok konsolowy |
| Wzorce | Facade, State, Strategy, Factory Method, Builder | Observer, DIP (`Player`, `Game`), Controller, Pure Fabrication |
| Testy | JUnit logiki (najwięcej przypadków) | Mockito sesji, renderer, protokół |
| UML | maszyna stanów, klasy (model/logic) | sekwencja, klasy (server/client) |
| Doc | scalony diagram klas | README, protokół |

Jedyna zależność między wami to interfejs `Game` i rekordy z etapu 0. Do tego czasu B pracuje
na stubie, a A nie dotyka sieci, więc nikt nie czeka na drugą osobę.
