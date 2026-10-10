package tree;

import java.util.ArrayList;
import java.util.List;

import data.Attribute;
import data.ContinuousAttribute;
import data.Data;

/**
 * Classe concreta che modella un nodo di split relativo a un attributo
 * indipendente continuo, estendendo la superclasse {@link SplitNode}.
 * Per un attributo continuo il nodo determina il miglior split
 * e da esso si formano due rami, corrispondenti alle condizioni
 * {@code <=} e {@code >} rispetto al valore di split selezionato.
 */
final class ContinuousNode extends SplitNode {

	private static final long serialVersionUID = 1L;

	/**
	 * Costruttore di classe. Invoca il costruttore della superclasse.
	 *
	 * @param trainingSet       training set complessivo
	 * @param beginExampleIndex indice iniziale del sotto-insieme di training
	 * @param endExampleIndex   indice finale del sotto-insieme di training
	 * @param attribute         attributo indipendente sul quale si definisce lo
	 *                          split
	 */
	ContinuousNode(Data trainingSet, int beginExampleIndex, int endExampleIndex,
			ContinuousAttribute attribute) {
		super(trainingSet, beginExampleIndex, endExampleIndex, attribute);
	}

	/**
	 * Implementazione del metodo astratto della superclasse. Scandisce gli
	 * esempi, ordinati rispetto all'attributo, e valuta come soglia candidata
	 * ogni valore dopo il quale l'attributo cambia, calcolando lo SSE dei due
	 * sotto-insiemi indotti ({@code <=} e {@code >}). Popola la lista
	 * {@code mapSplit} con i due {@code SplitInfo} della soglia migliore
	 * (SSE minimo); il ramo {@code >} viene rimosso se copre un solo esempio.
	 *
	 * @param trainingSet       training set complessivo
	 * @param beginExampleIndex indice iniziale del sotto-insieme di training
	 * @param endExampleIndex   indice finale del sotto-insieme di training
	 * @param attribute         attributo indipendente sul quale si definisce lo
	 *                          split
	 */
	void setSplitInfo(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
		// Update mapSplit defined in SplitNode -- contiene gli indici del
		// partizionamento
		Double currentSplitValue = (Double) trainingSet.getExplanatoryValue(beginExampleIndex, attribute.getIndex());
		double bestInfoVariance = 0;
		List<SplitInfo> bestMapSplit = null;

		for (int i = beginExampleIndex + 1; i <= endExampleIndex; i++) {
			Double value = (Double) trainingSet.getExplanatoryValue(i, attribute.getIndex());

			if (value.doubleValue() != currentSplitValue.doubleValue()) {
				double localVariance = new LeafNode(trainingSet, beginExampleIndex, i - 1).getVariance();
				double candidateSplitVariance = localVariance;

				localVariance = new LeafNode(trainingSet, i, endExampleIndex).getVariance();
				candidateSplitVariance += localVariance;
				if (bestMapSplit == null) {
					bestMapSplit = new ArrayList<SplitInfo>();
					bestMapSplit.add(new SplitInfo(currentSplitValue, beginExampleIndex, i - 1, 0, "<="));
					bestMapSplit.add(new SplitInfo(currentSplitValue, i, endExampleIndex, 1, ">"));
					bestInfoVariance = candidateSplitVariance;

				} else {
					if (candidateSplitVariance < bestInfoVariance) {
						bestInfoVariance = candidateSplitVariance;
						bestMapSplit.set(0, new SplitInfo(currentSplitValue, beginExampleIndex, i - 1, 0, "<="));
						bestMapSplit.set(1, new SplitInfo(currentSplitValue, i, endExampleIndex, 1, ">"));

					}
				}

				currentSplitValue = value;
			}
		}

		mapSplit = bestMapSplit;
		// rimuovo split inutili (che includono tutti gli esempi nella stessa
		// partizione)

		if ((mapSplit.get(1).getBeginindex() == mapSplit.get(1).getEndIndex())) {
			mapSplit.remove(1);

		}

	}

	/**
	 * Implementazione del metodo astratto che modella la condizione di test del
	 * nodo di split. Trattandosi di un attributo continuo, il valore in input
	 * viene confrontato con la soglia: se minore o uguale ad essa il test
	 * seleziona il ramo {@code 0} (condizione {@code <=}), se maggiore il ramo
	 * {@code 1} (condizione {@code >}), purché esista.
	 *
	 * @param value valore continuo dell'attributo che si vuole testare rispetto
	 *              alla soglia di split
	 * @return identificativo del ramo (indice in {@code mapSplit}) selezionato
	 *         dal test, o {@code -1} se nessun ramo soddisfa il test (ad esempio
	 *         per {@code NaN} o ramo {@code >} assente)
	 */
	int testCondition(Object value) {
		Double v = (Double) value;
		Double threshold = (Double) mapSplit.get(0).getSplitValue();
		if (v <= threshold) {
			return 0;
		} else if (v > threshold && mapSplit.size() > 1) {
			// condizione esplicita: esclude NaN e verifica che il ramo ">" esista
			return 1;
		} else {
			return -1;
		}
	}

	/**
	 * Invoca il metodo {@code toString()} della superclasse,
	 * specializzandolo per nodi di split a valori continui tramite
	 * l'aggiunta del prefisso {@code "CONTINUOUS "}.
	 *
	 * @return rappresentazione testuale del nodo di split continuo
	 */
	public String toString() {
		return "CONTINUOUS " + super.toString();
	}

}
