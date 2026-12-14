# Protokół klient–serwer

Protokół tekstowy: jedna linia to jeden komunikat, a słowa oddziela spacja.

## Serwer → klient

| Komunikat | Znaczenie |
|---|---|
| `WELCOME <WHITE\|BLACK>` | Przydzielony kolor |
| `MESSAGE <tekst>` | Informacja dla gracza, np. „Czekam na przeciwnika” |
| `START` | Obaj gracze są połączeni, gra rusza |
| `BOARD <64 znaki>` | Stan planszy |
| `TURN <WHITE\|BLACK>` | Czyja tura |
| `MOVED <WHITE\|BLACK> <ruch>` | Poprawny ruch, rozsyłany do obu graczy |
| `INVALID <powód>` | Ruch odrzucony, wysyłany tylko do autora |
| `OPPONENT_LEFT` | Przeciwnik się rozłączył, gra skończona |

## Klient → serwer

| Komunikat | Znaczenie |
|---|---|
| `MOVE <ruch>` | Ruch w formacie `A3-B4` |
| `QUIT` | Wyjście z gry |

Zachowanie serwera poza tabelami:
- Nieznana komenda dostaje `INVALID Unknown command`.
- Po `QUIT` serwer nic nie odpowiada i zamyka połączenie z tym graczem.
- Po `OPPONENT_LEFT` połączenie zostaje otwarte, ale każdy ruch dostaje `INVALID Game is over`.

## Format planszy (`BOARD`)

64 znaki, indeks `wiersz * 8 + kolumna`, gdzie wiersz 0 to rząd „1”, a kolumna 0 to „A”.

| Znak | Znaczenie |
|---|---|
| `.` | puste pole |
| `w` | biały pion |
| `b` | czarny pion |

Iteracja 2 doda `W` i `B` dla damek.

## Przykładowa wymiana

```
S→K1: WELCOME WHITE
S→K1: MESSAGE Waiting for opponent
S→K2: WELCOME BLACK
S→K*: START
S→K*: BOARD w.w.w.w..w.w.w.ww.w.w.w..................b.b.b.bb.b.b.b..b.b.b.b
S→K*: TURN WHITE
K1→S: MOVE C3-D4
S→K*: MOVED WHITE C3-D4
S→K*: BOARD ...
S→K*: TURN BLACK
K1→S: MOVE D4-E5
S→K1: INVALID Not your turn
```
