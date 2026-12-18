package warcaby;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

@SpringBootApplication
public class Server {
	static final int DEFAULT_PORT = 5000;
	static final String MOVE_PROMPT = "Podaj ruch (np. A3-B4):";

	public static void main(String[] args) throws IOException {
		// Spring uruchamia Hibernate i udostępnia repozytorium partii.
		try (ConfigurableApplicationContext context = SpringApplication.run(Server.class, args)) {
			int port = context.getEnvironment().getProperty("warcaby.port", Integer.class, DEFAULT_PORT);
			serve(port, context.getBean(GameRepository.class));
		}
	}

	private static void serve(int port, GameRepository games) throws IOException {
		// Utworzenie gniazda serwerowego nasłuchującego na wybranym porcie
		try (ServerSocket server = new ServerSocket(port)) {
			System.out.println("Serwer czeka na graczy na porcie " + server.getLocalPort());

    		// accept() blokuje wykonanie programu do połączenia pierwszego klienta
    		// Pierwszy klient otrzymuje białe piony
			try (Socket white = server.accept()) {
				PrintWriter whiteOutput = output(white);
				whiteOutput.println("Grasz białymi (B). Czekam na drugiego gracza.");
				// Oczekiwanie na połączenie drugiego klienta.
        		// Drugi klient otrzymuje czarne piony.
				try (Socket black = server.accept()) {
					PrintWriter blackOutput = output(black);
					blackOutput.println("Grasz czarnymi (C).");
					play(white, black, whiteOutput, blackOutput, games);
				}
			}
		}
	}

	private static void play(Socket white, Socket black, PrintWriter whiteOutput,
			PrintWriter blackOutput, GameRepository games) throws IOException {
		// Strumienie służące do odbierania ruchów od obu graczy
		BufferedReader whiteInput = input(white);
		BufferedReader blackInput = input(black);
		// Wznawiamy zapisaną partię albo ustawiamy piony do nowej gry.
		Board board = games.findById(GameState.CURRENT_GAME).map(GameState::toBoard).orElseGet(Board::new);
		// Wysłanie aktualnej planszy do obu klientów
		broadcast(board.toString(), whiteOutput, blackOutput);

		while (true) {
			// Pobranie koloru aktualnego gracza
			Piece player = board.getTurn();
			BufferedReader currentInput = player == Piece.WHITE ? whiteInput : blackInput;
			PrintWriter currentOutput = player == Piece.WHITE ? whiteOutput : blackOutput;
			PrintWriter otherOutput = player == Piece.WHITE ? blackOutput : whiteOutput;

			// O ruch prosimy wyłącznie gracza, który ma aktualnie turę
			currentOutput.println(MOVE_PROMPT);
			// Oczekiwanie na przesłanie ruchu przez klienta
			String move = currentInput.readLine();
			// null oznacza koniec strumienia, np. rozłączenie klienta
			if (move == null) {
				otherOutput.println("Drugi gracz się rozłączył.");
				return;
			}
			// Board sprawdza poprawność ruchu i aktualizuje stan gry
			if (board.play(player, move)) {
				// Zapisujemy pozycję i następną turę przed wysłaniem ruchu do klientów.
				games.save(new GameState(board));
    			// Poinformowanie obu graczy o wykonanym ruchu
				broadcast("Ruch " + player.symbol + ": " + move.trim(), whiteOutput, blackOutput);
				// Przesłanie zaktualizowanego stanu planszy
				broadcast(board.toString(), whiteOutput, blackOutput);
				// Niepoprawny ruch nie zmienia tury
			} else {
				currentOutput.println("Niepoprawny ruch.");
			}
		}
	}
	// Tworzy strumień do odbierania tekstu od klienta
	// BufferedReader pozwala odczytywać całe linie metodą readLine()
	private static BufferedReader input(Socket socket) throws IOException {
		return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
	}
	// Tworzy strumień do wysyłania tekstu do klienta.
	// true włącza automatyczne opróżnianie bufora przy println().
	private static PrintWriter output(Socket socket) throws IOException {
		return new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
	}

	// Wysyła tę samą wiadomość do obu graczy przez ich gniazda TCP
	// Zapewnia obu klientom dostęp do aktualnego stanu planszy
	private static void broadcast(String text, PrintWriter whiteOutput, PrintWriter blackOutput) {
		whiteOutput.println(text);
		blackOutput.println(text);
	}
}
