# Wzorce projektowe

Wzorce i zasady użyte w projekcie. Ścieżki są względem `src/main/java/pl/tp/checkers/`.

| Wzorzec | Klasy | Po co |
|---|---|---|
| Facade | `logic/Game`, `logic/CheckersGame` | Serwer korzysta z 5 metod i nie zna planszy ani reguł. |
| State | `logic/GameState`, `InProgressState`, `FinishedState` | Tury i koniec gry bez `if`-ów. |
| Strategy | `logic/MoveRule`, `SimpleMoveRule`, `SingleCaptureRule` | Każdy rodzaj ruchu to osobna klasa. |
| Factory Method | `logic/BoardFactory`, `StandardBoardFactory` | Gra dostaje gotową planszę startową. |
| Builder | `BoardBuilder` (testy) | Proste ustawianie pozycji w testach. |
| Observer | `client/ServerMessageListener`, `ConsoleView` | Połączenie z serwerem nie wie, kto wyświetla komunikaty. |
| Dependency Inversion | `Game`, `Player`, `MoveRule`, `BoardFactory` | Klasy zależą od interfejsów. |
| GRASP | cały projekt | Podział odpowiedzialności między klasy. |

## Facade

Interfejs `Game` to jedyne wejście do logiki gry. Ma metody `makeMove`, `getCurrentPlayer`,
`getBoardState`, `finish` i `isFinished`. Implementuje go `CheckersGame`, które w środku
korzysta z planszy, stanu gry i reguł ruchu.

Serwer zna tylko `Game`. W iteracji 2 GUI i bot też będą z niego korzystać, więc zmiany
w logice (np. dodanie damki) ich nie dotkną.

## State

`CheckersGame` przekazuje ruch do aktualnego stanu: `state.makeMove(this, player, move)`.

| Stan | Co robi z ruchem |
|---|---|
| `InProgressState(kolor)` | Ruch drugiego gracza odrzuca („Not your turn”). Po poprawnym ruchu zmienia stan na `InProgressState(przeciwnik)`. |
| `FinishedState` | Odrzuca każdy ruch („Game is over”). Gra przechodzi do niego, gdy gracz się rozłączy. |

Dzięki temu tury na przemian (zasada 2) nie wymagają `if`-ów w `CheckersGame`. W iteracji 2
wygrana, poddanie się i remis będą kolejnymi stanami. Diagram: [diagram-stanow.md](diagram-stanow.md).

## Strategy

`MoveRule` ma dwie metody: `matches` sprawdza, czy ruch pasuje do reguły, a `execute` wykonuje
go na planszy. `CheckersGame` ma listę reguł i wykonuje pierwszą, która pasuje:

- `SimpleMoveRule` - ruch o jedno pole po przekątnej do przodu (zasada 3),
- `SingleCaptureRule` - bicie, czyli skok o dwa pola nad pionem przeciwnika, do przodu
  lub do tyłu (zasada 4).

Lista zadań wymaga, żeby kolejne iteracje nie przepisywały logiki planszy. Ruch damki i bicie
wielokrotne dodamy jako nowe klasy `MoveRule`, a `Board` i obecne reguły zostaną bez zmian.

## Factory Method

`BoardFactory` ma jedną metodę `createBoard()`. `StandardBoardFactory` ustawia po 12 pionów
na ciemnych polach trzech pierwszych rzędów (zasada 2).

`CheckersGame` dostaje fabrykę w konstruktorze i nie wie, jak ustawić piony. Serwer podaje
`new StandardBoardFactory()`, a testy własny układ, np. `new CheckersGame(() -> board)`.
Lambda działa, bo `BoardFactory` ma tylko jedną metodę.

## Builder

`BoardBuilder` (w `src/test/java/pl/tp/checkers/logic/`) buduje planszę do testów:

```java
new BoardBuilder().white("C3").black("D4").build();
```

Bez niego każdy pion w teście wymagałby
`board.placePiece(Position.parse(...), new Piece(...))`.

## Observer

`ServerConnection` czyta linie od serwera i przekazuje je do `ServerMessageListener`
(`onMessage`, `onConnectionClosed`). Ten interfejs implementuje `ConsoleView`.

`ServerConnection` nie wie, kto wyświetla komunikaty. W iteracji 2 GUI zaimplementuje
ten sam interfejs.

## Dependency Inversion

- `GameSession` zależy od interfejsów `Game` i `Player`, a nie od `CheckersGame` i gniazd.
- `CheckersGame` zależy od interfejsów `BoardFactory` i `MoveRule`.

Na początku serwer działał z tymczasową implementacją `Game`, więc serwer i logika gry
powstawały równolegle. Potem wystarczyło podmienić ją na `CheckersGame` w jednej linii.
Testy `GameSession` używają mocków `Game` i `Player` (Mockito) zamiast prawdziwej gry
i gniazd. Bot w iteracji 2 będzie kolejną implementacją `Player`.

## GRASP

| Zasada | Gdzie |
|---|---|
| Information Expert | `Position.isDark()`, `Color.forward()`, `Field.isEmpty()` - metoda jest w klasie, która ma potrzebne dane. |
| Creator | `Board` tworzy swoje 64 pola `Field`. |
| Controller | `CheckersGame` przyjmuje ruchy w logice gry, `GameSession` zamienia komunikaty od klientów na wywołania `Game`. |
| Pure Fabrication | `Protocol` (format komunikatów) i `BoardRenderer` (rysowanie planszy w konsoli). |
| Low Coupling | `model` nie zależy od `logic`, a `logic` nie zależy od serwera ani klienta. |
| High Cohesion | `Board` tylko przechowuje piony, a każda reguła sprawdza jeden rodzaj ruchu. |

## Wzorce, których nie użyliśmy

Singleton, Adapter, Composite i Decorator nie były potrzebne w iteracji 1. Decorator może się
przydać w iteracji 3: klasa `LoggingGame implements Game` mogłaby opakować `CheckersGame`
i zapisywać ruchy do bazy danych.
