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

	/**
	 * Metodo {@code main} dell'applicazione. Acquisisce da tastiera la porta sulla quale 
	 * verra' hostato il server. In caso di argomenti invalidi verra' sollevata {@link NumberFormatException}
	 * 
	 *
	 * @param args argomenti da riga di comando
	 */

	public static void main(String[] args) {
		int port = 8080;

		if (args.length > 0) { 
				try {
					port = Integer.parseInt(args[0]);
	
				} catch (NumberFormatException e) {
					System.out.println("INVALID PORT: " + args[0]);
					System.err.println(e);
					System.out.println("Server will start on default port " + port);
				} 
	
			}

		new MultiServer(port);
		
	}
}