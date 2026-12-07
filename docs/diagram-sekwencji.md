# Diagram sekwencji: gracz wysyła ruch

Do uzupełnienia przez osobę B (patrz plan.md, etap 1).

```mermaid
sequenceDiagram
    actor Gracz
    participant Klient as CheckersClient
    participant SP as SocketPlayer
    participant GS as GameSession
    participant G as Game
    Gracz->>Klient: A3-B4
    Klient->>SP: MOVE A3-B4
    SP->>GS: handleMove(player, "A3-B4")
    GS->>G: makeMove(color, move)
    G-->>GS: MoveResult
```
