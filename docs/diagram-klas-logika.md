# Diagram klas: model i logika (osoba A)

Rozwijany w etapie 1, w etapie 3 scalany do [diagram-klas.md](diagram-klas.md).

```mermaid
classDiagram
    class Game {
        <<interface>>
        +makeMove(Color player, Move move) MoveResult
        +getCurrentPlayer() Color
        +getBoardState() String
        +finish() void
        +isFinished() boolean
    }
```
