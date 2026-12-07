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

Ruch wpisuje się w konsoli klienta w formacie `A3-B4` (pole startowe, myślnik, pole docelowe).
Bicie to skok o dwa pola po przekątnej, np. `C3-E5`. Wpisanie `quit` kończy grę.

Zasady w iteracji 1: rozstawienie początkowe, tury na przemian (zaczynają białe),
ruch pionem o jedno pole po przekątnej do przodu i pojedyncze bicie do przodu lub do tyłu.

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
