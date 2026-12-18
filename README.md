# TP – lista 4. Warcaby

Warcaby 8×8 dla dwóch osób. Ruchy wpisujemy w konsoli, np. `A3-B4`. Klienci łączą się z serwerem przez TCP. Serwer sprawdza ruch i wysyła planszę do obu graczy.

Pierwszy klient gra białymi, drugi czarnymi. Nową grę zaczynają białe. Pion chodzi po przekątnej do przodu. Można bić do przodu i do tyłu, po jednym pionie na turę. Bicie nie jest obowiązkowe.

## Jak uruchomić

Potrzebujesz JDK 17 lub nowszego i Mavena. Polecenia wpisuj w folderze z plikiem `pom.xml`.

1. Zbuduj projekt.

   ```powershell
   mvn clean package
   ```

2. W pierwszym terminalu odpal serwer.

   ```powershell
   java -jar target/warcaby-1.0-SNAPSHOT.jar
   ```

3. Otwórz dwa kolejne terminale i w każdym odpal klienta.

   ```powershell
   java -cp target/classes warcaby.Client
   ```

Domyślnie klient łączy się z `localhost:5000`. Jak grasz z drugiego komputera, podaj adres serwera i port, np. `java -cp target/classes warcaby.Client 192.168.1.10 5000`. Port serwera możesz zmienić, dopisując `--warcaby.port=5001` po nazwie JAR-a.

## Jak zagrać

Wpisuj ruch, kiedy konsola o niego poprosi. Na planszy `B` to biały pion, `C` to czarny, `.` to puste ciemne pole, a `-` to jasne pole.

Na świeżej planszy możesz zagrać tak:

1. Białe `A3-B4`
2. Czarne `D6-C5`
3. Białe `B4-D6` – bicie do przodu
4. Czarne `B6-C5`
5. Białe `D6-B4` – bicie do tyłu

Jak wpiszesz zły ruch, spróbuj jeszcze raz. Tura zmienia się po poprawnym ruchu.

## Zapis gry

Serwer startuje na Spring Boot. Po każdym poprawnym ruchu Spring Data JPA z Hibernate zapisuje planszę i kolejną turę w H2. Baza jest w pliku `data/warcaby.mv.db` i tworzy się automatycznie. Po restarcie można grać dalej od ostatniego zapisu.

Jeśli chcesz zacząć nową grę i zachować stary zapis, odpal serwer z inną nazwą bazy.

```powershell
java -jar target/warcaby-1.0-SNAPSHOT.jar --gra=nowa-gra
```

## Testy

```powershell
mvn test
```

Testy sprawdzają ustawienie pionów, tury, ruchy i bicia. Jest też test zapisu planszy i odczytu tury z H2.

## Diagram klas UML

```mermaid
classDiagram
    class Client
    class Server
    class GameRepository {
        <<interface>>
    }
    class GameState
    class Board {
        -Piece[][] fields
        -Piece turn
        ~play(player, text) boolean
        ~getTurn() Piece
    }
    class Piece {
        <<enumeration>>
        WHITE
        BLACK
        direction
        opponent() Piece
    }
    class Move {
        fromRow
        fromColumn
        toRow
        toColumn
    }
    Client ..> Server : TCP
    Server --> Board
    Server --> GameRepository
    GameRepository --> GameState
    GameState ..> Board
    Board --> Piece
    Board ..> Move
```

## Diagram sekwencji UML

```mermaid
sequenceDiagram
    participant B as Klient białych
    participant S as Serwer
    participant P as Plansza
    participant C as Klient czarnych
    participant R as Repozytorium JPA
    B->>S: Połączenie TCP
    C->>S: Połączenie TCP
    S-->>B: Plansza
    S-->>C: Plansza
    S-->>B: Prośba o ruch
    B->>S: A3-B4
    S->>P: play(WHITE, "A3-B4")
    alt Poprawny ruch
        P-->>S: true
        S->>R: Zapis planszy i następnej tury
        S-->>B: Ruch i aktualna plansza
        S-->>C: Ruch i aktualna plansza
        S-->>C: Prośba o ruch
    else Niepoprawny ruch
        P-->>S: false
        S-->>B: Informacja o błędzie
        S-->>B: Ponowna prośba o ruch
    end
```
