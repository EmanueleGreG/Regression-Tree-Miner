abstract class SplitNode extends Node {
	// Classe che collezione informazioni descrittive dello split
	class SplitInfo {

		// Valore di tipo Object (di un attributo indipendente) che definisce uno split
		protected Object splitValue;

		// Indice iniziale del sotto-intervallo del trainingset
		protected int beginIndex;

		// Indice finale del sotto-intervallo del trainingset
		protected int endIndex;

		// numero di split (nodi figli) originanti dal nodo corrente
		private int numberChild;

		// operatore matematico che definisce il test nel nodo corrente (“=” per valori
		// discreti)
		private String comparator = "=";

		// Costruttore che avvalora gli attributi di classe per split a valori discreti
		public SplitInfo(Object splitValue, int beginIndex, int endIndex, int numberChild) {
			this.splitValue = splitValue;
			this.beginIndex = beginIndex;
			this.endIndex = endIndex;
			this.numberChild = numberChild;
		}

		// Costruttore che avvalora gli attributi di classe per split a valori continui
		public SplitInfo(Object splitValue, int beginIndex, int endIndex, int numberChild, String comparator) {
			this.splitValue = splitValue;
			this.beginIndex = beginIndex;
			this.endIndex = endIndex;
			this.numberChild = numberChild;
			this.comparator = comparator;
		}

		// Restituisce l'indice iniziale del sotto-intervallo del trainingset
		public int getBeginindex() {
			return beginIndex;
		}

		// Restituisce l'indice finale del sotto-intervallo del trainingset
		public int getEndIndex() {
			return endIndex;
		}

		// restituisce il valore dello split
		public Object getSplitValue() {
			return splitValue;
		}

		// concatena in un oggetto String beginExampleIndex,endExampleIndex, child,
		// splitValue, comparator e stringa finale.
		public String toString() {
			return "child " + numberChild + " split value" + comparator + splitValue + "[Examples:" + beginIndex + "-"
					+ endIndex + "]";
		}

		// estituisce il valore dell'operatore matematico che definisce il test
		public String getComparator() {
			return comparator;
		}

	}

	// oggetto Attribute che modella l'attributo indipendente sul quale lo split è
	// generato
	protected Attribute attribute;

	// array per memorizzare gli split candidati in una struttura dati di dimensione
	// pari ai possibili
	protected SplitInfo mapSplit[];

	// attributo che contiene il valore di varianza a seguuito del partizionamento
	// indotto dallo split corrente
	private double splitVariance;

	// metodo abstract per generare le informazioni necessarie per split candidati
	// (in mapSplit[])
	protected abstract void setSplitInfo(Data trainingSet, int beginExampelIndex, int endExampleIndex,
			Attribute attribute);

	protected abstract int testCondition(Object value);

	// Invoca il costruttore della superclasse, ordina i valori
	// dell'attributo
	// di input per gli esempi beginExampleIndex-endExampleIndex
	// e sfrutta questo
	// ordinamento per determinare i possibili split e popolare l'array mapSplit[],
	// computa lo SSE
	// (splitVariance) per l'attributo usato nello split sulla base del
	// partizionamento indotto dallo split (lo
	// stesso è la somma degli SSE calcolati su ciascuno SplitInfo colelzioanto in
	// mapSplit)
	public SplitNode(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
		super(trainingSet, beginExampleIndex, endExampleIndex);
		this.attribute = attribute;
		trainingSet.sort(attribute, beginExampleIndex, endExampleIndex); // order by attribute
		setSplitInfo(trainingSet, beginExampleIndex, endExampleIndex, attribute);

		// compute variance
		splitVariance = 0;
		for (int i = 0; i < mapSplit.length; i++) {
			double localVariance = new LeafNode(trainingSet, mapSplit[i].getBeginindex(), mapSplit[i].getEndIndex())
					.getVariance();
			splitVariance += (localVariance);
		}
	}

	// restituisce l'oggetto per l'attributo usato per lo split
	public Attribute getAttribute() {
		return attribute;
	}

	// restituisce l'information gain per lo split corrente
	public double getVariance() {
		return splitVariance;
	}

	// restituisce il numero dei rami originanti nel nodo corrente
	public int getNumberOfChildren() {
		return mapSplit.length;
	}

	// restituisce le informazioni per il ramo in mapSplit[] indicizzato da child
	public SplitInfo getSplitInfo(int child) {
		return mapSplit[child];
	}

	// concatena le informazioni di ciascuno test (attributo, una String finale.
	// Necessario per la predizione di nuovi esempi
	public String formulateQuery() {
		String query = "";
		for (int i = 0; i < mapSplit.length; i++)
			query += (i + ":" + attribute + mapSplit[i].getComparator() + mapSplit[i].getSplitValue()) + "\n";
		return query;
	}

	// concatena le informazioni di ciascuno test (attributo, esempi Split) in una
	// String finale.
	public String toString() {
		String v = "DISCRETE SPLIT : attribute=" + attribute + " " + super.toString() + " Split Variance: " + getVariance()
				+ "\n";

		for (int i = 0; i < mapSplit.length; i++) {
			v += "\t" + mapSplit[i] + "\n";
		}

		return v;
	}
}
