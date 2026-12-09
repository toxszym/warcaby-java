# Diagram klas: model i logika (osoba A)

Rozwijany w etapie 1, w etapie 3 scalany do [diagram-klas.md](diagram-klas.md).

```mermaid
classDiagram
    direction TB

    namespace model {
        class Color {
            <<enumeration>>
            WHITE
            BLACK
            +opposite() Color
            +forward() int
        }
        class PieceType {
            <<enumeration>>
            MAN
        }
        class Position {
            <<record>>
            +col int
            +row int
            +parse(String text)$ Position
            +isOnBoard() boolean
            +isDark() boolean
        }
        class Move {
            <<record>>
            +from Position
            +to Position
            +parse(String text)$ Move
        }
        class Piece {
            <<record>>
            +color Color
            +type PieceType
            +symbol() char
        }
        class Field {
            -position Position
            -piece Piece
            +isDark() boolean
            +isEmpty() boolean
            +getPiece() Piece
            +setPiece(Piece piece) void
        }
        class Board {
            -fields Field[8][8]
            +getField(Position p) Field
            +getFields() List~Field~
            +getPiece(Position p) Piece
            +placePiece(Position p, Piece piece) void
            +removePiece(Position p) void
            +movePiece(Position from, Position to) void
            +toStateString() String
        }
    }

    namespace logic {
        class Game {
            <<interface>>
            +makeMove(Color player, Move move) MoveResult
            +getCurrentPlayer() Color
            +getBoardState() String
            +finish() void
            +isFinished() boolean
        }
        class CheckersGame {
            -board Board
            -rules List~MoveRule~
            -state GameState
            ~applyMove(Color player, Move move) MoveResult
            ~setState(GameState state) void
        }
        class MoveResult {
            <<record>>
            +valid boolean
            +message String
            +success()$ MoveResult
            +invalid(String reason)$ MoveResult
        }
        class GameState {
            <<interface>>
            +makeMove(CheckersGame game, Color player, Move move) MoveResult
            +currentPlayer() Color
            +isFinished() boolean
        }
        class InProgressState {
            <<record>>
            +currentPlayer Color
        }
        class FinishedState {
            <<record>>
            +currentPlayer Color
        }
        class MoveRule {
            <<interface>>
            +matches(Board board, Color player, Move move) boolean
            +execute(Board board, Move move) void
        }
        class SimpleMoveRule
        class SingleCaptureRule
        class BoardFactory {
            <<interface>>
            +createBoard() Board
        }
        class StandardBoardFactory
    }

    Board "1" *-- "64" Field
    Field --> Position
    Field o-- "0..1" Piece
    Piece --> Color
    Piece --> PieceType
    Move --> "2" Position

    Game <|.. CheckersGame : Facade
    CheckersGame --> Board
    CheckersGame --> GameState : State
    CheckersGame --> "*" MoveRule : Strategy
    CheckersGame ..> BoardFactory : Factory Method
    GameState <|.. InProgressState
    GameState <|.. FinishedState
    MoveRule <|.. SimpleMoveRule
    MoveRule <|.. SingleCaptureRule
    BoardFactory <|.. StandardBoardFactory
    StandardBoardFactory ..> Board : tworzy
    Game ..> MoveResult
```

`BoardBuilder` (wzorzec Builder) jest w `src/test` i służy tylko do budowania układów w testach.
Klasy serwera i klienta są w [diagram-klas-siec.md](diagram-klas-siec.md) (osoba B).
