# Diagram stanów gry

Stany gry to klasy wzorca State w pakiecie `logic`: `InProgressState(Color)` i `FinishedState`.
Przejścia wykonuje `CheckersGame` (przez `setState` wołane ze stanu albo w `finish()`).

```mermaid
stateDiagram-v2
    state "InProgressState(WHITE)" as White
    state "InProgressState(BLACK)" as Black
    state "FinishedState" as Finished

    [*] --> White: new CheckersGame(...)
    White --> Black: poprawny ruch białych
    Black --> White: poprawny ruch czarnych
    White --> White: ruch odrzucony / ruch czarnych (Not your turn)
    Black --> Black: ruch odrzucony / ruch białych (Not your turn)
    White --> Finished: finish()
    Black --> Finished: finish()
    Finished --> Finished: każdy ruch (Game is over)
```

W iteracji 2 dojdą stany wygranej białych, wygranej czarnych i remisu (zasada 9).
