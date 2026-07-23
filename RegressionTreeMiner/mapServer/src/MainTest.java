import java.io.FileNotFoundException;
import java.io.IOException;

import data.Data;
import data.TrainingDataException;
import tree.RegressionTree;
import server.UnknownValueException;
import utility.Keyboard;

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

		// Decisiione dell'utente
		int decision = 0;
		do {
			System.out.println("Learn Regression Tree from data [1]");
			System.out.println("Load Regression Tree from archive [2]");
			decision = Keyboard.readInt();
		} while (!(decision == 1) && !(decision == 2));

		String trainingTableName = "";
		System.out.print("Table name: ");
		trainingTableName = Keyboard.readString();

		RegressionTree tree = null;
		if (decision == 1) {

			// Fase di acquisizione dati
			System.out.println("Starting data acquisition phase!");
			Data trainingSet = null;
			try {
				trainingSet = new Data(trainingTableName);
			} catch (TrainingDataException e) {
				System.out.println(e);
				return;
			}

			// Fase di addestramento
			System.out.println("Starting learning phase!");
			tree = new RegressionTree(trainingSet);
			try {
				tree.salva(trainingTableName + ".dmp");
			} catch (IOException e) {
				System.out.println(e);
			}

		} else if (decision == 2) {

			System.out.println();

			// Carica i dati salvati precedentemente
			try {
				tree = RegressionTree.carica(trainingTableName + ".dmp");
			} catch (ClassNotFoundException | IOException e) {
				System.out.println(e);
				return;
			}

			// Stampa delle regole
			tree.printRules();
			tree.printTree();

			char answer = 'y';
			do {
				System.out.println();
				System.out.println("Starting prediction phase!");
				try {
					System.out.println(tree.predictClass());
				} catch (UnknownValueException e) {
					System.out.println(e);
				}

				System.out.println("Would you repeat ? (y/n)\n");
				answer = Keyboard.readChar();

			} while (Character.toUpperCase(answer) == 'Y');

		}

	}

}