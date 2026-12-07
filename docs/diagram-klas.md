# Diagram klas

Scalony diagram, tworzy go osoba A w etapie 3 z [diagram-klas-logika.md](diagram-klas-logika.md)
i [diagram-klas-siec.md](diagram-klas-siec.md). Do tego czasu poniżej jest tylko szkic.

```mermaid
classDiagram
    namespace logic {
        class Game {
            <<interface>>
            +makeMove(Color player, Move move) MoveResult
            +getCurrentPlayer() Color
            +getBoardState() String
            +finish() void
            +isFinished() boolean
        }
    }
    namespace server {
        class GameSession
        class Player {
            <<interface>>
            +getColor() Color
            +send(String msg) void
        }
    }
    GameSession --> Game
    GameSession --> "2" Player
```
