import server.MultiServer;

/**
 * Classe che modella il punto di avvio del lato server dell'applicazione
 * client/server. Ricava da riga di comando la porta di ascolto e istanzia
 * il {@link MultiServer}, che accetta le connessioni dei client e ne delega
 * la gestione a thread dedicati.
 */
public class MainTest {


	/** Porta di default su cui avviare il server. */
	private static final int DEFAULT_PORT = 8080;

	/** Minimo numero di porta accettato (la porta 0 è esclusa). */
	private static final int MIN_PORT = 1;

	/** Massimo numero di porta TCP (16 bit senza segno). */
	private static final int MAX_PORT = 65535;

	/**
	 * Metodo {@code main} dell'applicazione server. Ricava da riga di comando
	 * la porta su cui avviare il server e istanzia il {@link MultiServer}.
	 * L'argomento è opzionale: in sua assenza viene usata la porta di default
	 * {@value #DEFAULT_PORT}. Se l'argomento non è un intero valido
	 * ({@link NumberFormatException}) oppure è fuori dall'intervallo
	 * [{@value #MIN_PORT}, {@value #MAX_PORT}]
	 * ({@link IllegalArgumentException}), l'errore viene segnalato e il server
	 * viene comunque avviato sulla porta di default.
	 *
	 * @param args argomenti da riga di comando: {@code args[0]} (opzionale)
	 *             porta su cui avviare il server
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
				System.out.println("Server will start on default port: " + port);
			}

		}

		new MultiServer(port);

	}
}