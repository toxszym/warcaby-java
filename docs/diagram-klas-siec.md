# Diagram klas: protokół, serwer i klient (osoba B)

Rozwijany w etapie 1, w etapie 3 scalany do [diagram-klas.md](diagram-klas.md).

```mermaid
classDiagram
    class Game {
        <<interface>>
    }
    class FakeGame {
        -Color current
        -boolean finished
    }
    class Protocol {
        +DEFAULT_PORT$ int
        +WELCOME$ String
        +MOVE$ String
        +build(String... parts)$ String
        +command(String line)$ String
        +argument(String line)$ String
    }
    class CheckersServer {
        +main(String[] args)$ void
    }
    class GameSession {
        -Game game
        -Player white
        -Player black
        -ReentrantLock lock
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
        -Socket socket
        +listen(GameSession session) void
    }
    class CheckersClient {
        +main(String[] args)$ void
    }
    class ServerConnection {
        -Socket socket
        +send(String msg) void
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
        -PrintStream out
    }
    class BoardRenderer {
        +render(String state)$ String
    }
    Game <|.. FakeGame
    Player <|.. SocketPlayer
    CheckersServer ..> GameSession : tworzy
    CheckersServer ..> SocketPlayer : tworzy
    GameSession --> Game
    GameSession --> "2" Player
    SocketPlayer ..> GameSession : przekazuje linie
    ServerMessageListener <|.. ConsoleView
    CheckersClient ..> ServerConnection : tworzy
    CheckersClient ..> ConsoleView : tworzy
    ServerConnection ..> ServerMessageListener : powiadamia
    ConsoleView ..> BoardRenderer
    GameSession ..> Protocol
    CheckersServer ..> Protocol
    CheckersClient ..> Protocol
    ConsoleView ..> Protocol
    ServerConnection ..> SocketPlayer : TCP
```
