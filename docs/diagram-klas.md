# Diagram klas

Pełny diagram systemu (iteracja 1), scalony z [diagram-klas-logika.md](diagram-klas-logika.md)
(osoba A) i [diagram-klas-siec.md](diagram-klas-siec.md) (osoba B).

Pakiety:
- `model`: plansza i jej elementy, bez zasad gry
- `logic`: zasady gry za fasadą `Game`
- `protocol`: słowa kluczowe protokołu tekstowego
- `server`: przyjmowanie graczy i rozsyłanie komunikatów
- `client`: konsola gracza

Serwer i klient zależą od logiki tylko przez interfejs `Game`.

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
            +BOARD_SIZE$ int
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
            +getPosition() Position
            +isDark() boolean
            +isEmpty() boolean
            +getPiece() Piece
            +setPiece(Piece piece) void
        }
        class Board {
            -fields Field[][]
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
            +CheckersGame(BoardFactory factory)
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

    namespace protocol {
        class Protocol {
            +DEFAULT_PORT$ int
            +SEPARATOR$ String
            +WELCOME$ String
            +MESSAGE$ String
            +START$ String
            +BOARD$ String
            +TURN$ String
            +MOVED$ String
            +INVALID$ String
            +OPPONENT_LEFT$ String
            +MOVE$ String
            +QUIT$ String
            +build(String... parts)$ String
            +command(String line)$ String
            +argument(String line)$ String
        }
    }

    namespace server {
        class CheckersServer {
            +main(String[] args)$ void
        }
        class GameSession {
            -game Game
            -white Player
            -black Player
            -lock ReentrantLock
            +start() void
            +handleMessage(Player player, String line) void
            +playerLeft(Player player) void
        }
        class Player {
            <<interface>>
            +getColor() Color
            +send(String msg) void
        }
        class SocketPlayer {
            -socket Socket
            -color Color
            +listen(GameSession session) void
        }
    }

    namespace client {
        class CheckersClient {
            +main(String[] args)$ void
        }
        class ServerConnection {
            -socket Socket
            +send(String msg) void
            +quit() void
            +listen(ServerMessageListener listener) void
            +isClosed() boolean
            +close() void
        }
        class ServerMessageListener {
            <<interface>>
            +onMessage(String line) void
            +onConnectionClosed() void
        }
        class ConsoleView {
            -out PrintStream
        }
        class BoardRenderer {
            +render(String state)$ String
        }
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

    CheckersServer ..> GameSession : tworzy
    CheckersServer ..> SocketPlayer : tworzy
    CheckersServer ..> CheckersGame : tworzy
    CheckersServer ..> StandardBoardFactory : tworzy
    CheckersServer ..> Protocol
    GameSession --> Game
    GameSession --> "2" Player
    GameSession ..> Protocol
    Player <|.. SocketPlayer
    SocketPlayer ..> GameSession : przekazuje linie

    CheckersClient ..> ServerConnection : tworzy
    CheckersClient ..> ConsoleView : tworzy
    CheckersClient ..> Protocol
    ServerConnection ..> ServerMessageListener : powiadamia
    ServerMessageListener <|.. ConsoleView
    ConsoleView ..> BoardRenderer
    ConsoleView ..> Protocol
    BoardRenderer ..> Position

    ServerConnection ..> SocketPlayer : TCP
```

`BoardBuilder` (wzorzec Builder) jest w `src/test` i służy tylko do budowania układów w testach,
więc nie ma go na diagramie. Zaślepki `FakeGame` też już nie ma: serwer
tworzy prawdziwą grę `new CheckersGame(new StandardBoardFactory())`.
