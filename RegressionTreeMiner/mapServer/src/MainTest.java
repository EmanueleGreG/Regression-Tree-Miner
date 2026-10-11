import data.TrainingDataException;
import tree.RegressionTree;
import server.MultiServer;
import server.UnknownValueException;

/**
 * Classe di test del progetto. Acquisisce da tastiera il nome della tabella
 * della base di dati contenente il training set, esegue l'apprendimento di un
 * {@link RegressionTree}, ne stampa le regole di decisione e la struttura
 * dell'albero e infine entra nella fase di predizione, durante la quale
 * l'utente può classificare nuovi esempi inseriti da tastiera. L'intero
 * processo è ripetibile su richiesta dell'utente. Gestisce inoltre le
 * eccezioni {@link TrainingDataException} (errata acquisizione del training
 * set) e {@link UnknownValueException} (valore non valido in fase di
 * predizione).
 */

public class MainTest {

	/** Porta di default su cui avviare il server. */
	private static final int DEFAULT_PORT = 8080;

	/** Minimo numero di porta accettato (la porta 0 è esclusa). */
	private static final int MIN_PORT = 1;

	/** Massimo numero di porta TCP (16 bit senza segno). */
	private static final int MAX_PORT = 65535;

	/**
	 * Metodo {@code main} dell'applicazione. Acquisisce da tastiera la porta sulla
	 * quale
	 * verra' hostato il server. In caso di argomenti invalidi verra' sollevata
	 * {@link NumberFormatException}
	 * 
	 *
	 * @param args argomenti da riga di comando
	 */

	public static void main(String[] args) {
		int requestedPort;
		int port = DEFAULT_PORT;

		if (args.length > 0) {
			try {
				requestedPort = Integer.parseInt(args[0]);

				if (requestedPort < MIN_PORT || requestedPort > MAX_PORT) {
					throw new IllegalArgumentException(
							"Port out of range [" + MIN_PORT + ", " + MAX_PORT + "]: " + requestedPort);
				}

				port = requestedPort;

			} catch (IllegalArgumentException e) {
				System.err.println("[!] Invalid port: " + args[0] + " | " + e);
				System.out.println("Server will start on default port " + port);
			}

		}

		new MultiServer(port);

	}
}