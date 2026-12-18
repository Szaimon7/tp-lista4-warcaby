package warcaby;

import java.util.Locale;

import static warcaby.Piece.BLACK;
import static warcaby.Piece.WHITE;

final class Board {
	// Stały rozmiar planszy, wspólny dla wszystkich obiektów Board
	private static final int SIZE = 8;
	// Stan planszy: WHITE, BLACK lub null (puste pole)
	// Final chroni referencję do tablicy, a nie jej zawartość
	private final Piece[][] fields = new Piece[SIZE][SIZE];
	// Rozgrywkę zawsze rozpoczynają białe
	private Piece turn = WHITE;

	Board() {
		// row % 2 wyznacza pierwsze ciemne pole w wierszu
		// column += 2 pozwala pomijać wszystkie jasne pola
		for (int row = 0; row < SIZE; row++) {
			for (int column = row % 2; column < SIZE; column += 2) {
				if (row < 3) {
					fields[row][column] = WHITE;
				} else if (row >= 5) {
					fields[row][column] = BLACK;
				}
			}
		}
	}

	Piece getPiece(int row, int column) {
		return fields[row][column];
	}

	// Odtwarza planszę z zapisu. B i C oznaczają piony, kropka oznacza puste pole.
	Board(String position, Piece turn) {
		this.turn = turn;
		for (int row = 0; row < SIZE; row++) {
			for (int column = 0; column < SIZE; column++) {
				fields[row][column] = switch (position.charAt(row * SIZE + column)) {
					case 'B' -> WHITE;
					case 'C' -> BLACK;
					default -> null;
				};
			}
		}
	}

	// Zapisuje zawartość 64 pól po kolei, od A1 do H8.
	String position() {
		StringBuilder position = new StringBuilder(SIZE * SIZE);
		for (Piece[] row : fields) {
			for (Piece piece : row) {
				position.append(piece == null ? '.' : piece.symbol);
			}
		}
		return position.toString();
	}

	Piece getTurn() {
		return turn;
	}

	boolean play(Piece player, String text) {
		// Normalizacja zapisu ruchu, np. " a3-b4 " -> "A3-B4"
		text = text.trim().toUpperCase(Locale.ROOT);
		// Sprawdzenie aktualnej tury gracza oraz formatu ruchu
		// Wyrażenie regularne zapewnia współrzędne w granicach planszy
		if (player != turn || !text.matches("[A-H][1-8]-[A-H][1-8]")) {
			return false;
		}

		Move move = new Move(text);
		if (fields[move.fromRow][move.fromColumn] != player
				|| fields[move.toRow][move.toColumn] != null) {
			return false;
		}

		// Obliczenie różnicy współrzędnych
		// Zachowujemy znak zmiany wiersza, aby sprawdzić kierunek
		// Wartość bezwzględna kolumny umożliwia ruch w lewo i prawo
		int rows = move.toRow - move.fromRow;
		int columns = Math.abs(move.toColumn - move.fromColumn);

		// Zwykły ruch: jedno pole po przekątnej do przodu
		boolean step = rows == player.direction && columns == 1;
		// Potencjalne bicie: dwa pola po przekątnej w dowolnym kierunku
		boolean jump = Math.abs(rows) == 2 && columns == 2;

	if (jump) {
		// Wyznaczenie pola pomiędzy początkiem i końcem skoku
		// za pomocą średniej arytmetycznej współrzędnych
		int middleRow = (move.fromRow + move.toRow) / 2;
		int middleColumn = (move.fromColumn + move.toColumn) / 2;

		// Bicie jest dozwolone tylko wtedy, gdy na środkowym
		// polu znajduje się pion przeciwnika
    	if (fields[middleRow][middleColumn] != player.opponent()) {
        	return false;
    	}

    	// Usunięcie zbitego piona z planszy
    	fields[middleRow][middleColumn] = null;

	} else if (!step) {
    // Ruch nie jest ani biciem, ani poprawnym zwykłym ruchem
    return false;
	}

	// Usunięcie piona z pola początkowego
	fields[move.fromRow][move.fromColumn] = null;

	// Umieszczenie piona na polu docelowym
	fields[move.toRow][move.toColumn] = player;

	// Zmiana tury po poprawnym ruchu
	turn = turn.opponent();

	// Informacja o pomyślnym wykonaniu ruchu
	return true;
	}

@Override
public String toString() {

    // StringBuilder służy do efektywnego budowania tekstu planszy
    StringBuilder board = new StringBuilder("  A B C D E F G H\n");

    // Wyświetlanie wierszy od 8 do 1
    for (int row = SIZE - 1; row >= 0; row--) {

        // Wyświetlenie numeru wiersza
        board.append(row + 1);

        for (int column = 0; column < SIZE; column++) {

            // Pobranie zawartości aktualnego pola
            Piece piece = fields[row][column];

            // Wyznaczenie symbolu pustego pola
            // kropka oznacza ciemne pole, myślnik jasne
            char empty;

            if ((row + column) % 2 == 0) {
                empty = '.';
            } else {
                empty = '-';
            }

            // Odstęp pomiędzy polami
            board.append(' ');

            // Wyświetlenie pustego pola lub symbolu piona
            if (piece == null) {
                board.append(empty);
            } else {
                board.append(piece.symbol);
            }
        }

        // Przejście do następnego wiersza
        board.append('\n');
    }

    // Dodanie oznaczeń kolumn pod planszą
    // i zwrócenie gotowego tekstu
    return board.append("  A B C D E F G H").toString();
}
}
