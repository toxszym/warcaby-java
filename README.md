# Lista 4: Warcaby (iteracja 1)

Gra w warcaby klasyczne 8x8 w architekturze klient–serwer (gniazda TCP).
Walidacja ruchów odbywa się wyłącznie na serwerze, a klient jest konsolowy.
Plan pracy i podział na osoby: [plan.md](plan.md).

## Wymagania

- JDK 26
- Maven 3.9+

## Budowanie

```bash
mvn verify      # kompilacja + testy + Checkstyle + PMD
```

Osobno: `mvn test`, `mvn checkstyle:check`, `mvn pmd:check`.

## Uruchomienie

W trzech terminalach:

```bash
mvn -q compile exec:java@server                                  # serwer (port 58901)
mvn -q compile exec:java@client -Dexec.args="localhost 58901"    # gracz 1 (białe)
mvn -q compile exec:java@client -Dexec.args="localhost 58901"    # gracz 2 (czarne)
```

Albo bez Mavena, po `mvn compile`:

```bash
java -cp target/classes pl.tp.checkers.server.CheckersServer
java -cp target/classes pl.tp.checkers.client.CheckersClient localhost 58901
```

## Jak grać

Zasady w iteracji 1: rozstawienie początkowe, tury na przemian (zaczynają białe),
ruch pionem o jedno pole po przekątnej do przodu i pojedyncze bicie do przodu lub do tyłu.
Pierwszy podłączony klient gra białymi, drugi czarnymi.

### Format ruchów

Ruch to pole startowe, myślnik i pole docelowe, np. `C3-D4`. Pole zapisuje się literą kolumny
(`A`–`H`) i numerem rzędu (`1`–`8`). Wielkość liter nie ma znaczenia, więc `c3-d4` też działa.
Białe zaczynają w rzędach 1–3 i idą w górę planszy, czarne zaczynają w rzędach 6–8 i idą w dół.

Bicie to skok o dwa pola po przekątnej nad pionem przeciwnika, np. `D4-B6` zbija piona z `C5`.
Wpisanie `quit` kończy grę.

Klient nie sprawdza ruchów. Wysyła je na serwer, a ten odpowiada `INVALID` z powodem,
np. `Not your turn`, `Field D4 is occupied` albo `Illegal move C3-E5`.

### Protokół

Klient i serwer wymieniają linie tekstu przez TCP (domyślny port 58901). Każda linia to jedno
słowo-komenda i opcjonalny argument po spacji.

| Kierunek | Komunikaty |
|---|---|
| serwer → klient | `WELCOME`, `MESSAGE`, `START`, `BOARD`, `TURN`, `MOVED`, `INVALID`, `OPPONENT_LEFT` |
| klient → serwer | `MOVE <ruch>`, `QUIT` |

`BOARD` niesie planszę jako 64 znaki (`.` puste pole, `w` biały pion, `b` czarny pion),
a klient rysuje ją w konsoli. Gdy jeden gracz się rozłączy, drugi dostaje `OPPONENT_LEFT`
i gra się kończy. Pełny opis komunikatów: [docs/protocol.md](docs/protocol.md).

### Przykładowa rozgrywka

Białe przesuwają piona, czarne podstawiają się pod bicie, białe biją, a czarne odbijają.
Ruch białych poza kolejnością serwer odrzuca. Konsola białego gracza:

```
You play WHITE
Waiting for opponent
Game started. Enter moves like C3-D4, or quit.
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
Turn: WHITE
C3-D4
Moved: WHITE C3-D4
...
Turn: BLACK
E3-F4
Rejected: Not your turn
Moved: BLACK B6-C5
...
Turn: WHITE
D4-B6
Moved: WHITE D4-B6
...
Turn: BLACK
Moved: BLACK A7-C5
  A B C D E F G H
8   b   b   b   b 8
7 .   b   b   b   7
6   .   b   b   b 6
5 .   b   .   .   5
4   .   .   .   . 4
3 w   .   w   w   3
2   w   w   w   w 2
1 w   w   w   w   1
  A B C D E F G H
Turn: WHITE
```

`...` to plansza, którą serwer wysyła po każdym poprawnym ruchu.
Ta sama wymiana na poziomie protokołu jest w [docs/protocol.md](docs/protocol.md#przykładowa-wymiana).

## Struktura

```
src/main/java/pl/tp/checkers/
├── model/      model planszy (Board, Field, Piece, Position, Move, Color)
├── logic/      fasada Game, stany gry, reguły ruchu, fabryka planszy
├── protocol/   komunikaty protokołu tekstowego
├── server/     serwer gry
└── client/     klient konsolowy
docs/           diagramy UML (mermaid) i opis protokołu
```

## Dokumentacja

- [Protokół](docs/protocol.md)
- [Diagram klas](docs/diagram-klas.md)
- [Diagram sekwencji: wykonanie ruchu](docs/diagram-sekwencji.md)
- [Diagram stanów gry](docs/diagram-stanow.md)
- [Wzorce projektowe](docs/wzorce.md)
