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
	 * Metodo {@code main} dell'applicazione. Acquisisce da tastiera il nome
	 * della tabella contenente i dati di addestramento, istanzia l'albero di
	 * regressione, ne stampa le regole di decisione e la struttura
	 * dell'albero, quindi predice il valore di classe per esempi specificati
	 * dall'utente; l'operazione può essere ripetuta. In caso di errore
	 * nell'acquisizione del training set ({@link TrainingDataException}) il
	 * ciclo viene interrotto, mentre un valore non valido in fase di
	 * predizione ({@link UnknownValueException}) viene segnalato e
	 * l'esecuzione prosegue.
	 *
	 * @param args argomenti da riga di comando (non utilizzati)
	 */

	public static void main(String[] args) {
		new MultiServer(8080);
	}

}