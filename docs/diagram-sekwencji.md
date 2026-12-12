# Diagram sekwencji: gracz wysyła ruch

Ruch poprawny: plansza i tura trafiają do obu graczy. Ruch błędny: `INVALID` tylko do autora.

```mermaid
sequenceDiagram
    actor Gracz
    participant Klient as CheckersClient
    participant SC as ServerConnection
    participant CV as ConsoleView
    participant SP as SocketPlayer
    participant GS as GameSession
    participant G as Game
    Gracz->>Klient: A3-B4
    Klient->>SC: send("MOVE A3-B4")
    SC->>SP: MOVE A3-B4
    SP->>GS: handleMessage(player, "MOVE A3-B4")
    GS->>G: makeMove(color, move)
    G-->>GS: MoveResult
    alt ruch poprawny
        GS->>SP: send(MOVED, BOARD, TURN) do obu graczy
    else ruch błędny
        GS->>SP: send(INVALID powód) tylko do autora
    end
    SP->>SC: linie protokołu
    SC->>CV: onMessage(line)
    CV->>Gracz: komunikat i plansza
```
