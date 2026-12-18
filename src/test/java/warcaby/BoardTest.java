package warcaby;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static warcaby.Piece.BLACK;
import static warcaby.Piece.WHITE;

public class BoardTest {

	// JUnit tworzy nową instancję klasy dla każdego testu,
	// dlatego każdy test rozpoczyna się od nowej planszy
	private final Board board = new Board();

	// Test początkowego ustawienia pionów i pierwszej tury
	@Test
	public void setsUpPiecesOnDarkSquaresAndStartsWithWhite() {

		// Sprawdzenie wszystkich 64 pól planszy
		for (int row = 0; row < 8; row++) {
			for (int column = 0; column < 8; column++) {

				// Domyślnie oczekujemy pustego pola
				Piece expected = null;

				// Piony mogą znajdować się tylko na ciemnych polach
				if ((row + column) % 2 == 0) {

					// Białe zajmują trzy pierwsze wiersze,
					// a czarne trzy ostatnie
					if (row < 3) {
						expected = WHITE;
					} else if (row >= 5) {
						expected = BLACK;
					}
				}

				// Porównanie oczekiwanej i rzeczywistej zawartości pola
				assertEquals(expected, board.getPiece(row, column));
			}
		}

		// Białe powinny rozpoczynać rozgrywkę
		assertEquals(WHITE, board.getTurn());
	}

	// Test poprawnej zmiany tur
	@Test
	public void alternatesTurnsAfterValidMoves() {

		// Czarne nie mogą rozpocząć rozgrywki
		assertFalse(board.play(BLACK, "D6-C5"));

		// Poprawny ruch białych zapisany małymi literami
		assertTrue(board.play(WHITE, "a3-b4"));

		// Pole początkowe powinno być puste
		assertNull(board.getPiece(2, 0));

		// Biały pion powinien znajdować się na polu docelowym
		assertEquals(WHITE, board.getPiece(3, 1));

		// Po poprawnym ruchu białych następuje tura czarnych
		assertEquals(BLACK, board.getTurn());

		// Białe nie mogą wykonać dwóch ruchów z rzędu
		assertFalse(board.play(WHITE, "C3-D4"));

		// Czarne nie mogą poruszać pionem przeciwnika
		assertFalse(board.play(BLACK, "B4-A5"));

		// Poprawny ruch czarnych i powrót do tury białych
		assertTrue(board.play(BLACK, "D6-C5"));
		assertEquals(WHITE, board.getTurn());
	}

	// Test odrzucania błędnych ruchów bez zmiany tury
	@Test
	public void rejectsInvalidMovesWithoutChangingTurn() {

		// Pole początkowe poza planszą
		assertFalse(board.play(WHITE, "I3-B4"));

		// Ruch pionowy zamiast ruchu po przekątnej
		assertFalse(board.play(WHITE, "A3-A4"));

		// Pole docelowe jest zajęte
		assertFalse(board.play(WHITE, "A1-B2"));

		// Próba wykonania bicia bez piona przeciwnika
		assertFalse(board.play(WHITE, "A3-C5"));

		// Próba przeskoczenia własnego piona
		assertFalse(board.play(WHITE, "B2-D4"));

		// Niepoprawne ruchy nie zmieniły położenia piona ani tury
		assertEquals(WHITE, board.getPiece(2, 0));
		assertEquals(WHITE, board.getTurn());

		// Wykonanie dwóch poprawnych ruchów
		assertTrue(board.play(WHITE, "A3-B4"));
		assertTrue(board.play(BLACK, "D6-C5"));

		// Zwykły ruch do tyłu jest niedozwolony
		assertFalse(board.play(WHITE, "B4-A3"));

		// Pion pozostaje na swoim polu, a tura się nie zmienia
		assertEquals(WHITE, board.getPiece(3, 1));
		assertEquals(WHITE, board.getTurn());
	}

	// Test bicia do przodu i do tyłu
	@Test
	public void capturesForwardAndBackward() {

		// Przygotowanie planszy do wykonania bicia
		assertTrue(board.play(WHITE, "A3-B4"));
		assertTrue(board.play(BLACK, "D6-C5"));

		// Bicie do przodu
		assertTrue(board.play(WHITE, "B4-D6"));

		// Zbity pion powinien zostać usunięty z pola C5
		assertNull(board.getPiece(4, 2));

		// Biały pion powinien znajdować się na polu D6
		assertEquals(WHITE, board.getPiece(5, 3));

		// Po biciu następuje tura czarnych
		assertEquals(BLACK, board.getTurn());

		// Ustawienie kolejnego czarnego piona na polu C5
		assertTrue(board.play(BLACK, "B6-C5"));

		// Bicie do tyłu
		assertTrue(board.play(WHITE, "D6-B4"));

		// Pole zbitego piona i pole początkowe powinny być puste
		assertNull(board.getPiece(4, 2));
		assertNull(board.getPiece(5, 3));

		// Biały pion powinien znajdować się na polu B4
		assertEquals(WHITE, board.getPiece(3, 1));
	}

	// Test sprawdzający, czy bicie nie jest obowiązkowe
	@Test
	public void allowsAnOrdinaryMoveWhenACaptureIsAvailable() {

		// Przygotowanie sytuacji, w której możliwe jest bicie
		assertTrue(board.play(WHITE, "A3-B4"));
		assertTrue(board.play(BLACK, "D6-C5"));

		// Mimo możliwości bicia B4-D6 wykonujemy zwykły ruch
		assertTrue(board.play(WHITE, "C3-D4"));

		// Niezbity czarny pion nadal znajduje się na polu C5
		assertEquals(BLACK, board.getPiece(4, 2));
	}
}
