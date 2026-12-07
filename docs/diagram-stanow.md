# Diagram stanów gry

Do uzupełnienia przez osobę A (patrz plan.md, etap 1).

```mermaid
stateDiagram-v2
    [*] --> TuraBialych
    TuraBialych --> TuraCzarnych: poprawny ruch białych
    TuraCzarnych --> TuraBialych: poprawny ruch czarnych
    TuraBialych --> Zakonczona: finish()
    TuraCzarnych --> Zakonczona: finish()
    Zakonczona --> [*]
```
