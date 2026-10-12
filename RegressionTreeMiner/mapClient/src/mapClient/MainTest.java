package mapClient;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

import utility.Keyboard;

/**
 * Classe che modella il lato client dell'applicazione client/server.
 * Si connette al server tramite socket e ne pilota il funzionamento
 * secondo il protocollo dell'applicazione, offrendo all'utente
 * l'interfaccia testuale per apprendere o caricare un albero di
 * regressione e per interrogarlo in fase di predizione.
 */

public final class MainTest {

	/**
	 * Metodo {@code main} del client. Ricava da {@code args} indirizzo e porta
	 * del server, apre la connessione socket e i relativi stream oggetto,
	 * quindi dialoga con il server: invia la scelta dell'utente (apprendimento
	 * dai dati oppure caricamento da archivio) e il nome della tabella/file,
	 * riceve e stampa la struttura dell'albero e infine, ciclicamente su
	 * richiesta dell'utente, gestisce la fase di predizione inoltrando al
	 * server la scelta del ramo ad ogni nodo di split. Se il server risponde
	 * con un messaggio di errore in fase di acquisizione, apprendimento o
	 * caricamento, il client lo stampa e termina; in fase di predizione lo
	 * stampa e consente di ripetere. In caso di host non risolvibile
	 * ({@link UnknownHostException}) o di errori di comunicazione
	 * ({@link IOException}, {@link ClassNotFoundException}) stampa il messaggio
	 * relativo e termina.
	 *
	 * @param args argomenti da riga di comando: {@code args[0]} indirizzo del
	 *             server, {@code args[1]} porta di ascolto del server
	 */
	public static void main(String[] args) {

		InetAddress addr;
		try {
			addr = InetAddress.getByName(args[0]);
		} catch (UnknownHostException e) {
			System.out.println(e.toString());
			return;
		}
		Socket socket = null;
		ObjectOutputStream out = null;
		ObjectInputStream in = null;
		try {
			socket = new Socket(addr, Integer.parseInt(args[1]));
			System.out.println(socket);
			out = new ObjectOutputStream(socket.getOutputStream());
			in = new ObjectInputStream(socket.getInputStream());
			; // stream con richieste del client

		} catch (IOException e) {
			System.out.println(e.toString());
			return;
		}

		String answer = "";
		int decision = 0;

		do {
			System.out.println("Learn Regression Tree from data [1]");
			System.out.println("Load Regression Tree from archive [2]");
			decision = Keyboard.readInt();

			if (decision != 1 && decision != 2) {
				System.out.println("[!] Unknown command. Try again");
			}
		} while (!(decision == 1) && !(decision == 2));

		String tableName = "";
		System.out.println("Table name:");
		tableName = Keyboard.readString();
		try {

			if (decision == 1) {
				System.out.println("Starting data acquisition phase!");

				out.writeObject(0);
				out.writeObject(tableName);
				answer = in.readObject().toString();
				if (!answer.equals("OK")) {
					System.out.println(answer);
					return;
				}

				System.out.println("Starting learning phase!");
				out.writeObject(1);

			} else {
				System.out.println("Starting loading phase!");
				out.writeObject(2);
				out.writeObject(tableName);

			}

			answer = in.readObject().toString();
			if (!answer.equals("OK")) {
				System.out.println(answer);
				return;
			}

			// Ricezione e stampa dell'albero
			System.out.println("********* TREE **********\n");
			System.out.println(in.readObject().toString());
			System.out.println("*************************\n");

			char risp = 'y';

			do {
				out.writeObject(3);

				System.out.println("Starting prediction phase!");
				answer = in.readObject().toString();

				while (answer.equals("QUERY")) {
					// Ricevuto "QUERY": leggo il testo della domanda e lo mostro
					answer = in.readObject().toString();
					System.out.println(answer);
					int path = Keyboard.readInt();
					out.writeObject(path);
					answer = in.readObject().toString();
				}

				if (answer.equals("OK")) { // Reading prediction
					answer = in.readObject().toString();
					System.out.println("Predicted class:" + answer);

				} else { // Printing error message
					System.out.println(answer);
				}

				do {
					System.out.println("Would you repeat ? (y/n)");
					risp = Keyboard.readChar();

					if (Character.toUpperCase(risp) != 'Y' && Character.toUpperCase(risp) != 'N') {
						System.out.println("[!] Unknown command. Try again");

					}

				} while (Character.toUpperCase(risp) != 'Y' && Character.toUpperCase(risp) != 'N');

			} while (Character.toUpperCase(risp) == 'Y');

		} catch (IOException | ClassNotFoundException e) {
			System.out.println("[!] Communication with server failed | " + e);

		}
	}

}