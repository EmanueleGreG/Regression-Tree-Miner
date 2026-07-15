package tree;

import data.*;
import java.util.List;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Classe astratta che modella l'astrazione dell'entità nodo di split
 * (continuo o discreto) dell'albero di decisione, estendendo la
 * superclasse {@link Node}. Un nodo di split rappresenta un test su un
 * attributo indipendente e da esso si dipartono uno o più rami, uno per
 * ogni possibile esito del test. La classe espone, tramite la inner class
 * {@link SplitInfo}, le informazioni descrittive di ciascun ramo.
 * Le sottoclassi concrete (es. {@link DiscreteNode}) implementano i
 * metodi astratti per generare gli split candidati e valutare la
 * condizione di test.
 */
public abstract class SplitNode extends Node implements Comparable<SplitNode> {

	private static final long serialVersionUID = 1L;

	/**
	 * Classe interna che aggrega tutte le informazioni descrittive di un
	 * singolo split (ramo) originato dal nodo di split corrente.
	 */
	static final class SplitInfo implements Serializable {

		private static final long serialVersionUID = 1L;

		/**
		 * Valore di tipo {@code Object} (di un attributo indipendente) che
		 * definisce uno split.
		 */
		private Object splitValue;

		/** Indice iniziale del sotto-intervallo del training set. */
		private int beginIndex;

		/** Indice finale del sotto-intervallo del training set. */
		private int endIndex;

		/** Numero di split (nodi figli) originanti dal nodo corrente. */
		private int numberChild;

		/**
		 * Operatore matematico che definisce il test nel nodo corrente
		 * ({@code "="} per valori discreti).
		 */
		private String comparator = "=";

		/**
		 * Costruttore che avvalora gli attributi di classe per split a
		 * valori discreti.
		 *
		 * @param splitValue  valore dell'attributo che definisce lo split
		 * @param beginIndex  indice iniziale del sotto-intervallo
		 * @param endIndex    indice finale del sotto-intervallo
		 * @param numberChild numero progressivo del figlio
		 */
		protected SplitInfo(Object splitValue, int beginIndex, int endIndex, int numberChild) {
			this.splitValue = splitValue;
			this.beginIndex = beginIndex;
			this.endIndex = endIndex;
			this.numberChild = numberChild;
		}

		/**
		 * Costruttore che avvalora gli attributi di classe per generici
		 * split (da usare per valori continui), specificando esplicitamente
		 * l'operatore di comparazione.
		 *
		 * @param splitValue  valore dell'attributo che definisce lo split
		 * @param beginIndex  indice iniziale del sotto-intervallo
		 * @param endIndex    indice finale del sotto-intervallo
		 * @param numberChild numero progressivo del figlio
		 * @param comparator  operatore matematico che definisce il test
		 */
		protected SplitInfo(Object splitValue, int beginIndex, int endIndex, int numberChild, String comparator) {
			this.splitValue = splitValue;
			this.beginIndex = beginIndex;
			this.endIndex = endIndex;
			this.numberChild = numberChild;
			this.comparator = comparator;
		}

		/**
		 * Restituisce l'indice iniziale del sotto-intervallo del training
		 * set associato a questo split.
		 *
		 * @return valore del membro {@code beginIndex}
		 */
		protected int getBeginindex() {
			return beginIndex;
		}

		/**
		 * Restituisce l'indice finale del sotto-intervallo del training
		 * set associato a questo split.
		 *
		 * @return valore del membro {@code endIndex}
		 */
		protected int getEndIndex() {
			return endIndex;
		}

		/**
		 * Restituisce il valore dell'attributo che definisce lo split.
		 *
		 * @return valore del membro {@code splitValue}
		 */
		protected Object getSplitValue() {
			return splitValue;
		}

		/**
		 * Concatena in un oggetto {@code String} i valori di
		 * {@code beginIndex}, {@code endIndex}, {@code numberChild},
		 * {@code splitValue} e {@code comparator} e restituisce la stringa
		 * finale.
		 *
		 * @return rappresentazione testuale dello split
		 */
		public String toString() {
			return "child " + numberChild + " split value" + comparator + splitValue + "[Examples:" + beginIndex + "-"
					+ endIndex + "]";
		}

		/**
		 * Restituisce l'operatore matematico che definisce il test.
		 *
		 * @return valore del membro {@code comparator}
		 */
		protected String getComparator() {
			return comparator;
		}

	}

	/**
	 * Oggetto {@link Attribute} che modella l'attributo indipendente sul
	 * quale lo split è generato.
	 */
	private Attribute attribute;

	/**
	 * ArrayList di dimensione pari al numero dei possibili valori di test,
	 * necessario a memorizzare gli split candidati
	 */
	protected List<SplitInfo> mapSplit = new ArrayList<SplitInfo>();

	/**
	 * Valore di varianza ottenuto a seguito del partizionamento indotto
	 * dallo split corrente.
	 */
	private double splitVariance;

	/**
	 * Metodo astratto per generare le informazioni necessarie per ciascuno
	 * degli split candidati e popolare il Set {@code mapSplit}.
	 *
	 * @param trainingSet       training set complessivo
	 * @param beginExampelIndex indice iniziale del sotto-insieme di training
	 * @param endExampleIndex   indice finale del sotto-insieme di training
	 * @param attribute         attributo indipendente sul quale si definisce lo
	 *                          split
	 */
	protected abstract void setSplitInfo(Data trainingSet, int beginExampelIndex, int endExampleIndex,
			Attribute attribute);

	/**
	 * Metodo astratto che modella la condizione di test del nodo di split.
	 * Ad ogni valore di test corrisponde un ramo dello split.
	 *
	 * @param value valore dell'attributo che si vuole testare rispetto a tutti gli
	 *              split
	 * @return identificativo del ramo (indice in {@code mapSplit.get()})
	 *         selezionato dal test
	 */
	protected abstract int testCondition(Object value);

	/**
	 * Costruttore di classe. Invoca il costruttore della superclasse,
	 * ordina i valori dell'attributo di input per gli esempi compresi tra
	 * {@code beginExampleIndex} e {@code endExampleIndex} e sfrutta questo
	 * ordinamento per determinare i possibili split e popolare il Set
	 * {@code mapSplit.get()}. Computa inoltre lo SSE ({@code splitVariance})
	 * per l'attributo usato nello split sulla base del partizionamento
	 * indotto, calcolato come somma degli SSE ottenuti su ciascuno
	 * {@link SplitInfo} collezionato in {@code mapSplit}.
	 *
	 * @param trainingSet       training set complessivo
	 * @param beginExampleIndex indice iniziale del sotto-insieme di training
	 * @param endExampleIndex   indice finale del sotto-insieme di training
	 * @param attribute         attributo indipendente sul quale si definisce lo
	 *                          split
	 */
	protected SplitNode(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
		super(trainingSet, beginExampleIndex, endExampleIndex);
		this.attribute = attribute;
		trainingSet.sort(attribute, beginExampleIndex, endExampleIndex); // order by attribute
		setSplitInfo(trainingSet, beginExampleIndex, endExampleIndex, attribute);

		// compute variance
		splitVariance = 0;
		for (int i = 0; i < mapSplit.size(); i++) {
			double localVariance = new LeafNode(trainingSet, mapSplit.get(i).getBeginindex(),
					mapSplit.get(i).getEndIndex())
					.getVariance();
			splitVariance += (localVariance);
		}
	}

	/**
	 * Restituisce l'oggetto {@link Attribute} usato per lo split.
	 *
	 * @return riferimento al membro {@code attribute}
	 */
	protected Attribute getAttribute() {
		return attribute;
	}

	/**
	 * Restituisce il valore di varianza (SSE) associato allo split
	 * corrente.
	 *
	 * @return valore del membro {@code splitVariance}
	 */
	protected double getVariance() {
		return splitVariance;
	}

	/**
	 * Restituisce il numero di rami originanti nel nodo corrente.
	 *
	 * @return cardinalità del Set {@code mapSplit.size()}
	 */
	protected int getNumberOfChildren() {
		return mapSplit.size();
	}

	/**
	 * Restituisce le informazioni per il ramo {@code child} di
	 * {@code mapSplit.get()}.
	 *
	 * @param child indice del ramo nel Set {@code mapSplit}
	 * @return oggetto {@link SplitInfo} corrispondente al ramo richiesto
	 */
	protected SplitInfo getSplitInfo(int child) {
		return mapSplit.get(child);
	}

	/**
	 * Concatena le informazioni di ciascun test (attributo, operatore e
	 * valore) in un'unica {@code String}, necessaria per la predizione
	 * di nuovi esempi.
	 *
	 * @return stringa contenente la formulazione completa dei test
	 */
	protected String formulateQuery() {
		String query = "";
		for (int i = 0; i < mapSplit.size(); i++)
			query += (i + ":" + attribute.getName() + mapSplit.get(i).getComparator() + mapSplit.get(i).getSplitValue())
					+ "\n";
		return query;
	}

	/**
	 * Confronta questo nodo con un altro rispetto all'information gain,
	 * ossia in base al valore di {@code splitVariance} (varianza minore = gain
	 * maggiore).
	 *
	 * @param o nodo di split da confrontare
	 * @return 0 se le varianze sono uguali, -1 se quella corrente è minore, 1 se
	 *         maggiore
	 */
	@Override
	public int compareTo(SplitNode o) {
		if (splitVariance == o.splitVariance) {
			return 0;
		} else if (splitVariance < o.splitVariance) {
			return -1;
		} else {
			return 1;
		}
	}

	/**
	 * Concatena le informazioni di ciascun test (attributo, esempi coperti,
	 * varianza di split) in un'unica {@code String}.
	 *
	 * @return rappresentazione testuale del nodo di split e dei suoi rami
	 */
	public String toString() {
		String v = "SPLIT : attribute=" + attribute.getName() + " " + super.toString() + " Split Variance: "
				+ getVariance()
				+ "\n";

		for (int i = 0; i < mapSplit.size(); i++) {
			v += "\t" + mapSplit.get(i) + "\n";
		}

		return v;
	}
}
