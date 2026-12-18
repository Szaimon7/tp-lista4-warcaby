package warcaby;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client {
	public static void main(String[] args) throws IOException {

		// Jeśli nie podano adresu serwera, wykorzystujemy localhost
		String host = args.length == 0 ? "localhost" : args[0];

		// Jeśli nie podano portu, wykorzystujemy domyślny port serwera
		int port = args.length < 2 ? Server.DEFAULT_PORT : Integer.parseInt(args[1]);

		// Nawiązanie połączenia TCP z serwerem
		// Try-with-resources automatycznie zamyka gniazdo
		try (Socket socket = new Socket(host, port)) {

			// Strumień do odczytywania danych wpisywanych przez użytkownika
			BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

			// Strumień do odbierania wiadomości od serwera
			// InputStreamReader zamienia bajty na znaki w kodowaniu UTF-8
			BufferedReader server = new BufferedReader(
					new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

			// Strumień do wysyłania ruchów do serwera
			// Argument true włącza automatyczne opróżnianie bufora przy println()
			PrintWriter output = new PrintWriter(
					new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

			String message;

			// Odbieranie wiadomości od serwera aż do zakończenia strumienia
			// readLine() blokuje wykonanie programu do otrzymania kolejnej linii
			while ((message = server.readLine()) != null) {

				// Wyświetlenie otrzymanej wiadomości w konsoli
				System.out.println(message);

				// Klient pobiera ruch tylko wtedy, gdy serwer o niego poprosi
				// equals() porównuje zawartość napisów, a nie ich referencje
				if (Server.MOVE_PROMPT.equals(message)) {

					// Odczytanie ruchu wpisanego przez użytkownika
					String move = console.readLine();

					// Zakończenie programu w przypadku końca wejścia konsoli
					if (move == null) {
						return;
					}

					// Przesłanie ruchu do serwera
					// Poprawność ruchu jest sprawdzana po stronie serwera
					output.println(move);
				}
			}
		}
	}
}