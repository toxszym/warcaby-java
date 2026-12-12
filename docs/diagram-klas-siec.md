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
    Game <|.. FakeGame
    Player <|.. SocketPlayer
    CheckersServer ..> GameSession : tworzy
    CheckersServer ..> SocketPlayer : tworzy
    GameSession --> Game
    GameSession --> "2" Player
    SocketPlayer ..> GameSession : przekazuje linie
```
