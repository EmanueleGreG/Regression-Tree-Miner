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
public final class ContinuousNode extends SplitNode {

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
	protected ContinuousNode(Data trainingSet, int beginExampleIndex, int endExampleIndex,
			ContinuousAttribute attribute) {
		super(trainingSet, beginExampleIndex, endExampleIndex, attribute);
	}

	/**
	 * Implementazione del metodo astratto necessario a generare le informazioni
	 * necessarie per ciascuno degli split candidati e popolare il Set
	 * {@code mapSplit}.
	 *
	 * @param trainingSet       training set complessivo
	 * @param beginExampleIndex indice iniziale del sotto-insieme di training
	 * @param endExampleIndex   indice finale del sotto-insieme di training
	 * @param attribute         attributo indipendente sul quale si definisce lo
	 *                          split
	 */
	protected void setSplitInfo(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
		// Update mapSplit defined in SplitNode -- contiene gli indici del
		// partizionamento
		Double currentSplitValue = (Double) trainingSet.getExplanatoryValue(beginExampleIndex, attribute.getIndex());
		double bestInfoVariance = 0;
		List<SplitInfo> bestMapSplit = null;

		for (int i = beginExampleIndex + 1; i <= endExampleIndex; i++) {
			Double value = (Double) trainingSet.getExplanatoryValue(i, attribute.getIndex());
			
			if (value.doubleValue() != currentSplitValue.doubleValue()) {
				// System.out.print(currentSplitValue +" var ");
				double localVariance = new LeafNode(trainingSet, beginExampleIndex, i - 1).getVariance();
				double candidateSplitVariance = localVariance;

				localVariance = new LeafNode(trainingSet, i, endExampleIndex).getVariance();
				candidateSplitVariance += localVariance;
				// System.out.println(candidateSplitVariance);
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
	 * nodo di split. Poiché un attributo continuo, il valore in input viene
	 * confrontato rispetto alla soglia: se minore o uguale ad essa il test
	 * seleziona il ramo {@code 0} (condizione {@code <=}), altrimenti il ramo
	 * {@code 1} (condizione {@code >}).
	 *
	 * @param value valore continuo dell'attributo che si vuole testare rispetto
	 *              alla soglia di split
	 * @return identificativo del ramo (indice in {@code mapSplit}) selezionato
	 *         dal test
	 */
	protected int testCondition(Object value) {
		Double v = (Double) value;
		Double threshold = (Double) mapSplit.get(0).getSplitValue();
		if (v <= threshold) {
			return 0;
		} else if(mapSplit.size() > 1) {
			return 1;
		} else {
			return -1;  //non esiste
		}
	}

	/**
	 * Concatena le informazioni di ciascun test (attributo, esempi coperti,
	 * varianza di split) in un'unica {@code String}.
	 *
	 * @return rappresentazione testuale del nodo di split e dei suoi rami
	 */
	public String toString() {
		return " CONTINUOUS " + super.toString();
	}

}
