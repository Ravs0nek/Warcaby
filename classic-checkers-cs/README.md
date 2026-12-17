# Classic Checkers (Java)

Sieciowa gra w klasyczne warcaby w języku Java (Maven), oparta na architekturze klient–serwer, wzorcach projektowych oraz testach jednostkowych JUnit 5.

## Architektura i podział na moduły

### 1. Warstwa wspólna, model domenowy i reguły (`com.checkers.common`)
- **Model planszy i pionków**: `PieceColor`, `Position` (walidacja współrzędnych $8 \times 8$ i konwersja notacji `A1`–`H8`), `Piece`, `Field`, `Board`.
- **Factory Pattern (`BoardFactory`)** — tworzenie planszy standardowej oraz pustej.
- **Command Pattern (`MoveCommand`)** — reprezentacja ruchu (`playerColor`, `from`, `to`) oraz parsowanie i formatowanie notacji (np. `A3-B4` / `a3-b4`).
- **Strategy Pattern (`RuleSet`, `Iteration1RuleSet`)** — interfejs zasad oraz implementacja pierwszej iteracji (ruch o 1 pole po przekątnej do przodu, pojedyncze bicie o 2 pola z usunięciem zbitego pionka, sprawdzanie dostępnych ruchów).

### 2. Warstwa serwera i stanów rozgrywki (`com.checkers.server`)
- **Serwer i sesje**: `GameServer`, `GameSession`, `ClientHandler` — obsługa połączeń klientów, przebieg partii oraz komunikacja sieciowa.
- **Maszyna stanów gry**: `GameState`, `WaitingForPlayersState`, `TurnState`, `GameOverState` — zarządzanie fazami oczekiwania na graczy, turami oraz zakończeniem rozgrywki.

### 3. Warstwa klienta (`com.checkers.client`)
- **Klient i widok konsolowy**: `GameClient`, `ConsoleView` — łączenie z serwerem, wyświetlanie stanu gry w konsoli oraz obsługa wejścia gracza.

### 4. Testy i dokumentacja (`src/test`, `docs`)
- **Testy jednostkowe (`com.checkers.common`)**: `BoardTest`, `Iteration1RuleSetTest`.
- **Diagramy UML (`docs/`)**: `class-diagram.puml`, `sequence-diagram.puml`.

## Struktura katalogów

```text
classic-checkers-cs/
├── docs/
│   ├── class-diagram.puml
│   └── sequence-diagram.puml
├── src/
│   ├── main/java/com/checkers/
│   │   ├── client/
│   │   │   ├── ConsoleView.java
│   │   │   └── GameClient.java
│   │   ├── common/
│   │   │   ├── Board.java
│   │   │   ├── BoardFactory.java
│   │   │   ├── Field.java
│   │   │   ├── Iteration1RuleSet.java
│   │   │   ├── MoveCommand.java
│   │   │   ├── Piece.java
│   │   │   ├── PieceColor.java
│   │   │   ├── Position.java
│   │   │   └── RuleSet.java
│   │   └── server/
│   │       ├── ClientHandler.java
│   │       ├── GameOverState.java
│   │       ├── GameServer.java
│   │       ├── GameSession.java
│   │       ├── GameState.java
│   │       ├── TurnState.java
│   │       └── WaitingForPlayersState.java
│   └── test/java/com/checkers/
│       └── common/
│           ├── BoardTest.java
│           └── Iteration1RuleSetTest.java
└── pom.xml
```

## Instrukcja uruchomienia

### Wymagania
- **Java JDK** (zgodne z konfiguracją w `pom.xml`)
- **Apache Maven** (`mvn`)

### 1. Uruchomienie testów jednostkowych
W katalogu `classic-checkers-cs` wykonaj:
```bash
mvn test
```

### 2. Kompilacja i budowanie projektu
```bash
mvn clean compile
# lub paczkowanie:
mvn clean package
```

### 3. Uruchomienie serwera i klientów
Uruchom serwer oraz co najmniej dwóch klientów (w osobnych terminalach, z katalogu `classic-checkers-cs`):

```bash
# Uruchomienie serwera:
mvn exec:java -Dexec.mainClass="com.checkers.server.GameServer"

# Uruchomienie klienta (w osobnym terminalu dla każdego gracza):
mvn exec:java -Dexec.mainClass="com.checkers.client.GameClient"
```

Alternatywnie, po kompilacji (`mvn clean compile`), klasy można uruchomić bezpośrednio przez `java`:
```bash
java -cp target/classes com.checkers.server.GameServer
java -cp target/classes com.checkers.client.GameClient
```
*(Jeśli w `pom.xml` skonfigurowano konkretny port lub argumenty wiersza poleceń dla `GameServer` / `GameClient`, dopisz je na końcu komendy).*

## Podział prac w zespole
- **Użytkownik A** — model domenowy i wzorce w pakiecie `common` (`Position`, `Piece`, `Field`, `Board`, `BoardFactory`, `MoveCommand`, `RuleSet`, `Iteration1RuleSet`) oraz testy jednostkowe (`BoardTest`, `Iteration1RuleSetTest`).
- **Użytkownik B** — obsługa serwera i stanów gry w pakiecie `server` (`GameServer`, `GameSession`, `ClientHandler`, `GameState`, `WaitingForPlayersState`, `TurnState`, `GameOverState`), klient konsolowy w pakiecie `client` (`GameClient`, `ConsoleView`) oraz diagramy UML w `docs/`.