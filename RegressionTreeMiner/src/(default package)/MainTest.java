import tree.*;
import utility.Keyboard;

import java.io.FileNotFoundException;

import data.*;

/**
 * Classe di test del progetto. Acquisisce il training set da file,
 * esegue l'apprendimento di un {@link RegressionTree}, ne stampa le
 * regole di decisione e la struttura dell'albero e infine entra nella
 * fase di predizione, durante la quale l'utente può classificare nuovi
 * esempi inseriti da tastiera. L'intero processo è ripetibile su
 * richiesta dell'utente. Gestisce inoltre le eccezioni
 * {@link TrainingDataException} (errata acquisizione del training set) e
 * {@link UnknownValueException} (valore non valido in fase di predizione).
 */

public class MainTest {

	/**
	 * Metodo {@code main} dell'applicazione. Carica il training set da
	 * file, istanzia l'albero di regressione, ne stampa le regole di
	 * decisione e la struttura dell'albero, quindi predice il valore di
	 * classe per esempi specificati dall'utente; l'operazione può essere
	 * ripetuta. In caso di errore nell'acquisizione del training set
	 * ({@link TrainingDataException}) il ciclo viene interrotto, mentre un
	 * valore non valido in fase di predizione
	 * ({@link UnknownValueException}) viene segnalato e l'esecuzione
	 * prosegue.
	 *
	 * @param args argomenti da riga di comando (non utilizzati)
	 */

	public static void main(String[] args) {

		Double value;
		char answer = 'y';
		do {
			try {
				String fileName = "servo.dat";
				System.out.println("Training set:\n" + fileName + "\nStarting data acquisition phase!");

				Data trainingSet = new Data(fileName);

				System.out.println("Starting learning phase!");
				RegressionTree tree = new RegressionTree(trainingSet);

				tree.printRules();

				System.out.println("Starting prediction phase!");
				tree.printTree();

				value = tree.predictClass();

				System.out.println(value);

			} catch (UnknownValueException e) {
				System.out.println(e.toString());
			} catch (TrainingDataException e) {
				System.out.println(e.toString());
				break;
			}
			System.out.println("Would you repeat ? (y/n)\n");
			answer = Keyboard.readChar();

		} while (answer == 'y');

	}

}
