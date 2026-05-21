import java.io.FileNotFoundException;
import tree.*;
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
	public static void main(String[] args) throws FileNotFoundException{
		Data trainingSet= new Data("servo.dat");
		
		RegressionTree tree=new RegressionTree(trainingSet);
		
		tree.printRules();
		
		tree.printTree();
		
	}

}
