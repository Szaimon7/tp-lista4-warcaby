package warcaby;

final class Move {
	final int fromRow;
	final int fromColumn;
	final int toRow;
	final int toColumn;

	// Zamienia tekstowy zapis ruchu, np. A3-B4,
	// -> na indeksy tablicy planszy od 0 do 7
	// Odejmowanie 'A' i '1' przelicza oznaczenia pól
	// -> na współrzędne liczbowe
	Move(String text) {
		fromColumn = text.charAt(0) - 'A';
		fromRow = text.charAt(1) - '1';
		toColumn = text.charAt(3) - 'A';
		toRow = text.charAt(4) - '1';
	}
}
