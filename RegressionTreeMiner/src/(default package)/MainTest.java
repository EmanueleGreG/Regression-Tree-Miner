import tree.*;
import utility.Keyboard;

import java.io.FileNotFoundException;

import data.*;

/**
 * Classe di test del progetto. Istanzia un oggetto {@link Data} a partire
 * dal file {@code servo.dat}, esegue l'apprendimento di un
 * {@link RegressionTree} sul training set caricato e ne stampa le regole
 * e le informazioni complessive dell'albero.
 */
public class MainTest {

	/**
	 * Metodo {@code main} dell'applicazione. Carica il training set da
	 * file, istanzia l'albero di regressione, ne stampa le regole di
	 * decisione e la struttura dell'albero.
	 *
	 * @param args argomenti da riga di comando (non utilizzati)
	 * @throws FileNotFoundException se il file di training set non viene trovato
	 */
	public static void main(String[] args) {

		Double value;
		char answer = 'y';
		do {
			try {
				String fileName = "prova.dat";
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
