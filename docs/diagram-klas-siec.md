# Diagram klas: protokół, serwer i klient (osoba B)

Rozwijany w etapie 1, w etapie 3 scalany do [diagram-klas.md](diagram-klas.md).

```mermaid
classDiagram
    class Game {
        <<interface>>
    }
    class GameSession
    class Player {
        <<interface>>
        +getColor() Color
        +send(String msg) void
    }
    GameSession --> Game
    GameSession --> "2" Player
```
