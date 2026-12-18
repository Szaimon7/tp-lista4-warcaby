package warcaby;

// Typ wyliczeniowy reprezentujący dwa kolory pionów
// Każdy kolor ma symbol wyświetlany na planszy
// oraz kierunek zwykłego ruchu: +1 lub -1
enum Piece {
	WHITE('B', 1),
	BLACK('C', -1);

	final char symbol;
	final int direction;

	Piece(char symbol, int direction) {
		this.symbol = symbol;
		this.direction = direction;
	}

	// Zwraca przeciwny kolor. Wykorzystywana przy zmianie tury
	// -> oraz sprawdzaniu, czy bity pion należy do przeciwnika
	Piece opponent() {
    	if (this == WHITE) {
        return BLACK;
    	} else {
        	return WHITE;
    	}
	}
}
