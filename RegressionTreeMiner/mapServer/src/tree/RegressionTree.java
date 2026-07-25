package tree;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.TreeSet;

import data.*;
import server.UnknownValueException;
import utility.Keyboard;

/**
 * Classe che modella l'intero albero di decisione come insieme di
 * sotto-alberi. Ogni istanza di {@code RegressionTree} rappresenta un
 * sotto-albero caratterizzato da un nodo radice ({@code root}) e da un
 * array di sotto-alberi figli ({@code childTree[]}). La classe espone
 * i metodi per l'apprendimento ricorsivo dell'albero a partire dal
 * training set e per la stampa dell'albero appreso e delle regole di
 * decisione associate.
 */
public final class RegressionTree implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Radice del sotto-albero corrente. */
	private Node root;

	/**
	 * Array di sotto-alberi originanti nel nodo {@code root}: vi è un
	 * elemento nell'array per ogni figlio del nodo.
	 */
	private RegressionTree childTree[];

	/**
	 * Costruttore privato senza argomenti. Istanzia un sotto-albero
	 * dell'intero albero. Utilizzato internamente in fase di costruzione
	 * ricorsiva dei sotto-alberi figli.
	 */
	private RegressionTree() {

	}

	/**
	 * Costruttore di classe. Istanzia un albero di regressione e avvia
	 * l'induzione dell'albero a partire dagli esempi del training set in
	 * input. Il numero minimo di esempi per foglia è fissato al 10%
	 * della dimensione del training set.
	 *
	 * @param trainingSet training set complessivo su cui apprendere l'albero
	 */
	public RegressionTree(Data trainingSet) {

		learnTree(trainingSet, 0, trainingSet.getNumberOfExamples() - 1, trainingSet.getNumberOfExamples() * 10 / 100);
	}

	/**
	 * Verifica se il sotto-insieme corrente può essere coperto da un nodo
	 * foglia, controllando che il numero di esempi del training set
	 * compresi tra {@code begin} ed {@code end} sia minore o uguale di
	 * {@code numberOfExamplesPerLeaf}.
	 *
	 * @param trainingSet             training set complessivo
	 * @param begin                   indice iniziale del sotto-insieme di training
	 * @param end                     indice finale del sotto-insieme di training
	 * @param numberOfExamplesPerLeaf numero minimo di esempi per foglia
	 * @return {@code true} se il sotto-insieme può essere coperto da una foglia,
	 *         {@code false} altrimenti
	 */
	private boolean isLeaf(Data trainingSet, int begin, int end, int numberOfExamplesPerLeaf) {
		return (end - begin + 1) <= numberOfExamplesPerLeaf;
	}

	/**
	 * Per ciascun attributo indipendente istanzia il {@link DiscreteNode}
	 * associato e seleziona il nodo di split con minore varianza tra i
	 * {@code DiscreteNode} istanziati. Ordina la porzione di
	 * {@code trainingSet} corrente (tra {@code begin} ed {@code end})
	 * rispetto all'attributo indipendente del nodo di split selezionato e
	 * restituisce il nodo scelto.
	 *
	 * @param trainingSet training set complessivo
	 * @param begin       indice iniziale del sotto-insieme di training
	 * @param end         indice finale del sotto-insieme di training
	 * @return nodo di split migliore per il sotto-insieme di training
	 */
	private SplitNode determineBestSplitNode(Data trainingSet, int begin, int end) {
		TreeSet<SplitNode> ts = new TreeSet<SplitNode>();
		SplitNode currentNode = null;
		SplitNode bestNode = null;
		int index = 0;

		for (int i = 0; i < trainingSet.getNumberOfExplanatoryAttributes(); i++) {

			Attribute a = trainingSet.getExplanatoryAttribute(i);

			/*
			 * if - else per determinare se il currentNode e' appartiene
			 * a DiscreteNode o ContinuousNode
			 */
			if (a instanceof DiscreteAttribute) {
				DiscreteAttribute attribute = (DiscreteAttribute) trainingSet.getExplanatoryAttribute(i);
				currentNode = new DiscreteNode(trainingSet, begin, end, attribute);

			} else {
				ContinuousAttribute attribute = (ContinuousAttribute) trainingSet.getExplanatoryAttribute(i);
				currentNode = new ContinuousNode(trainingSet, begin, end, attribute);

			}

			ts.add(currentNode);

		}

		bestNode = ts.getFirst();
		index = bestNode.getAttribute().getIndex();

		/*
		 * Ordina la porzione corrente [begin, end] rispetto all'attributo indipendente
		 * selezionato, la cui varianza e' minore
		 */
		trainingSet.sort(trainingSet.getExplanatoryAttribute(index), begin, end);

		return bestNode;
	}

	/**
	 * Genera un sotto-albero a partire dal sotto-insieme di input,
	 * istanziando un nodo fogliare (se {@code isLeaf()} risulta vero)
	 * oppure un nodo di split. In quest'ultimo caso determina il miglior
	 * nodo di split rispetto al sotto-insieme di input
	 * ({@code determineBestSplitNode()}) e gli associa un sotto-albero
	 * avente radice il nodo medesimo ({@code root}) e un numero di rami
	 * pari al numero di figli determinati dallo split ({@code childTree[]}).
	 * Ricorsivamente, per ogni oggetto {@code RegressionTree} in
	 * {@code childTree[]} viene re-invocato {@code learnTree()} su una
	 * porzione ridotta del sotto-insieme attuale. Nel caso in cui il nodo
	 * di split non origini figli, il nodo viene trasformato in foglia.
	 *
	 * @param trainingSet             training set complessivo
	 * @param begin                   indice iniziale del sotto-insieme di training
	 * @param end                     indice finale del sotto-insieme di training
	 * @param numberOfExamplesPerLeaf numero massimo di esempi che una foglia deve
	 *                                contenere
	 */
	private void learnTree(Data trainingSet, int begin, int end, int numberOfExamplesPerLeaf) {
		if (isLeaf(trainingSet, begin, end, numberOfExamplesPerLeaf)) {
			// determina la classe che compare piu' frequentemente nella partizione corrente
			root = new LeafNode(trainingSet, begin, end);
		} else // split node
		{
			root = determineBestSplitNode(trainingSet, begin, end);

			if (root.getNumberOfChildren() > 1) {
				childTree = new RegressionTree[root.getNumberOfChildren()];
				for (int i = 0; i < root.getNumberOfChildren(); i++) {
					childTree[i] = new RegressionTree();
					SplitNode.SplitInfo info = ((SplitNode) root).getSplitInfo(i);
					childTree[i].learnTree(trainingSet, info.getBeginindex(), info.getEndIndex(),
							numberOfExamplesPerLeaf);
				}
			} else {
				root = new LeafNode(trainingSet, begin, end);
			}
		}
	}

	/**
	 * Stampa su standard output le informazioni dell'intero albero,
	 * incluse le intestazioni di apertura e chiusura della sezione
	 * {@code TREE}.
	 */
	public void printTree() {
		System.out.println(treeToString());
	}

	public String treeToString () {
		StringBuilder sb = new StringBuilder();
		sb.append("********* TREE **********\n\n");
		sb.append(toString());
		sb.append("*************************\n");

		return sb.toString();
	}

	/**
	 * Concatena in una {@code String} tutte le informazioni di
	 * {@code root} e di {@code childTree[]} correnti, invocando i relativi
	 * metodi {@code toString()}. Nel caso in cui {@code root} sia un nodo
	 * di split, vengono concatenate anche le informazioni dei rami. Viene
	 * usata l'operazione {@code instanceof} per riconoscere se {@code root}
	 * è un {@link SplitNode} o un {@link LeafNode}.
	 *
	 * @return rappresentazione testuale dell'intero (sotto-)albero
	 */
	public String toString() {
		String tree = root.toString() + "\n";

		if (root instanceof LeafNode) {

		} else // split node
		{
			for (int i = 0; i < childTree.length; i++)
				tree += childTree[i];
		}
		return tree;
	}

	/**
	 * Stampa su standard output le regole di decisione dell'albero,
	 * racchiuse tra le intestazioni di apertura e chiusura della sezione
	 * {@code RULES}. La costruzione della stringa è delegata a
	 * {@link #rulesToString()}.
	 */
	public void printRules() {
		System.out.println(rulesToString());
	}

	/**
	 * Metodo di supporto a {@link #printRules()}. Concatena alle
	 * informazioni in {@code current} (relative ai nodi di split del
	 * livello superiore) quelle del nodo {@code root} del sotto-albero
	 * corrente: se il nodo corrente è di split il metodo viene invocato
	 * ricorsivamente, propagando le condizioni accumulate; se è di foglia,
	 * visualizza tutte le informazioni concatenate fino alla regola
	 * completa.
	 *
	 * @param current stringa contenente le condizioni in AND accumulate dai nodi di
	 *                split antecedenti
	 */
	protected void printRules(String current) {
		if (root instanceof LeafNode) {
			System.out.println(current
					+ " ==> Class="
					+ ((LeafNode) root).getPredictedClassValue());
		} else {
			SplitNode splitRoot = (SplitNode) root;
			for (int i = 0; i < childTree.length; i++) {
				SplitNode.SplitInfo info = splitRoot.getSplitInfo(i);
				String condition = splitRoot.getAttribute().getName()
						+ info.getComparator()
						+ info.getSplitValue();
				String newCurrent = current.isEmpty() ? condition : current + " AND " + condition;
				childTree[i].printRules(newCurrent);
			}
		}
	}

	/**
	 * Restituisce le regole di decisione dell'albero come stringa, senza
	 * stamparle su standard output.
	 *
	 * @return rappresentazione testuale delle regole dell'albero
	 */
	public String rulesToString() {
		StringBuilder sb = new StringBuilder();
		sb.append("********* RULES **********\n\n");
		buildRules("", sb);
		sb.append("*************************\n");
		return sb.toString();
	}

	/**
	 * Metodo di supporto a {@link #rulesToString()}. Accumula in
	 * {@code sb} le condizioni dei nodi di split incontrati lungo il
	 * cammino, fino alle foglie.
	 *
	 * @param current condizioni in AND accumulate dai nodi antecedenti
	 * @param sb      buffer su cui accumulare le regole
	 */
	private void buildRules(String current, StringBuilder sb) {
		if (root instanceof LeafNode) {
			sb.append(current)
					.append(" ==> Class=")
					.append(((LeafNode) root).getPredictedClassValue())
					.append("\n");
		} else {
			SplitNode splitRoot = (SplitNode) root;
			for (int i = 0; i < childTree.length; i++) {
				SplitNode.SplitInfo info = splitRoot.getSplitInfo(i);
				String condition = splitRoot.getAttribute().getName()
						+ info.getComparator()
						+ info.getSplitValue();
				String newCurrent = current.isEmpty() ? condition : current + " AND " + condition;
				childTree[i].buildRules(newCurrent, sb);
			}
		}
	}

	/**
	 * Acquisisce da tastiera un nuovo esempio e ne predice il valore di
	 * classe attraversando ricorsivamente l'albero. Se il nodo {@code root}
	 * corrente è una foglia, l'attraversamento termina e viene restituito
	 * il valore di classe predetto. Altrimenti vengono visualizzate le
	 * informazioni di ciascun ramo dello split corrente
	 * ({@link SplitNode#formulateQuery()}), si acquisisce da tastiera
	 * l'indice del ramo desiderato e si prosegue ricorsivamente sul figlio
	 * di {@code root} in {@code childTree[]} individuato dal valore letto.
	 *
	 * @return valore di classe predetto per l'esempio acquisito
	 * @throws UnknownValueException se il valore acquisito da tastiera non
	 *                               consente di selezionare un ramo valido del nodo
	 *                               di split
	 *                               (valore mancante o fuori range)
	 */

	public Double predictClass() throws UnknownValueException {
		if (root instanceof LeafNode) {
			return ((LeafNode) root).getPredictedClassValue();
		} else {
			int risp;
			System.out.println(((SplitNode) root).formulateQuery());
			risp = Keyboard.readInt();
			if (risp == -1 || risp >= root.getNumberOfChildren()) {
				throw new UnknownValueException(
						"The answer should be an integer between 0 and " + (root.getNumberOfChildren() - 1) + "!");
			} else {
				return childTree[risp].predictClass();
			}

		}
	}

	/**
	 * Variante della predizione per esecuzione client/server. Attraversa
	 * l'albero delegando al client, tramite socket, la scelta del ramo ad
	 * ogni nodo di split: invia {@code "QUERY"} seguito dal testo della
	 * domanda, quindi legge dal client l'indice del ramo selezionato.
	 * Raggiunta una foglia restituisce il valore di classe predetto.
	 *
	 * @param in  stream di input dal quale leggere la scelta del client
	 * @param out stream di output sul quale inviare le domande al client
	 * @return valore di classe predetto per l'esempio classificato
	 * @throws UnknownValueException  se l'indice ricevuto non seleziona un ramo
	 *                                valido del nodo di split
	 * @throws java.io.IOException    se si verifica un errore di comunicazione
	 * @throws ClassNotFoundException se l'oggetto letto dallo stream non è
	 *                                deserializzabile
	 */
	public Double predictClass(java.io.ObjectInputStream in, java.io.ObjectOutputStream out)
			throws UnknownValueException, java.io.IOException, ClassNotFoundException {
		if (root instanceof LeafNode) {
			return ((LeafNode) root).getPredictedClassValue();
		} else {
			out.writeObject("QUERY");
			out.writeObject(((SplitNode) root).formulateQuery());
			int risp = (Integer) in.readObject();
			if (risp == -1 || risp >= root.getNumberOfChildren()) {
				throw new UnknownValueException(
						"The answer should be an integer between 0 and " + (root.getNumberOfChildren() - 1) + "!");
			} else {
				return childTree[risp].predictClass(in, out);
			}
		}
	}

	/**
	 * Serializza l'intero albero di regressione su file. L'albero e tutte
	 * le strutture ad esso aggregate (nodi, attributi, informazioni di
	 * split) vengono scritte in forma binaria tramite un
	 * {@link ObjectOutputStream}.
	 *
	 * @param nomeFile nome del file su cui salvare l'albero
	 * @throws FileNotFoundException se il file non può essere creato o aperto in
	 *                               scrittura
	 * @throws IOException           se si verifica un errore durante la scrittura
	 */

	public void salva(String nomeFile) throws FileNotFoundException, IOException {
		FileOutputStream outFile = new FileOutputStream(nomeFile);
		ObjectOutputStream outStream = new ObjectOutputStream(outFile);
		outStream.writeObject(this);
		outStream.close();
	}

	/**
	 * Carica un albero di regressione precedentemente serializzato da file.
	 * L'albero viene deserializzato tramite un {@link ObjectInputStream} e
	 * restituito al chiamante.
	 *
	 * @param nomeFile nome del file da cui caricare l'albero
	 * @return l'albero di regressione contenuto nel file
	 * @throws FileNotFoundException  se il file indicato non esiste
	 * @throws IOException            se si verifica un errore durante la lettura
	 * @throws ClassNotFoundException se la classe dell'oggetto serializzato non
	 *                                viene trovata durante la deserializzazione
	 */

	public static RegressionTree carica(String nomeFile)
			throws FileNotFoundException, IOException, ClassNotFoundException {
		FileInputStream inFile = new FileInputStream(nomeFile);
		ObjectInputStream inStream = new ObjectInputStream(inFile);
		RegressionTree rTree = (RegressionTree) inStream.readObject();
		inStream.close();
		return rTree;
	}

}