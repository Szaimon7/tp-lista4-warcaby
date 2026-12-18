package warcaby;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class GameState {
	// Serwer prowadzi jedną partię, więc kolejne zapisy aktualizują ten sam rekord.
	static final long CURRENT_GAME = 1L;

	@Id
	private Long id;

	@Column(nullable = false, length = 64)
	private String position;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, name = "next_player")
	private Piece turn;

	protected GameState() {
	}

	GameState(Board board) {
		id = CURRENT_GAME;
		position = board.position();
		turn = board.getTurn();
	}

	Board toBoard() {
		return new Board(position, turn);
	}
}
