package warcaby;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:warcaby-test",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class GameRepositoryTest {
	@Autowired
	private GameRepository games;

	@Test
	void restoresBoardAndTurnAfterUpdatingSavedGame() {
		Board board = new Board();
		games.save(new GameState(board));

		assertTrue(board.play(Piece.WHITE, "A3-B4"));
		games.save(new GameState(board));

		// Odczytujemy zapis w nowej transakcji repozytorium.
		Board restored = games.findById(GameState.CURRENT_GAME).orElseThrow().toBoard();
		assertEquals(1L, games.count());
		assertEquals(board.toString(), restored.toString());
		assertEquals(Piece.BLACK, restored.getTurn());
		assertTrue(restored.play(Piece.BLACK, "D6-C5"));
	}
}
