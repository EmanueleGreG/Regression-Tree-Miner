package tree;

import data.*;

/**
 * Classe concreta che modella l'entità nodo fogliare dell'albero di
 * decisione, estendendo la superclasse {@link Node}. Un nodo fogliare
 * rappresenta una foglia dell'albero a cui è associato un valore di
 * predizione, calcolato come media dei valori dell'attributo di classe
 * degli esempi del sotto-insieme di training coperto dal nodo.
 */
public final class LeafNode extends Node {

    private static final long serialVersionUID = 1L;
	/** Valore dell'attributo di classe espresso nella foglia corrente. */
    private Double predictedClassValue;

    /**
     * Costruttore di classe. Istanzia un oggetto invocando il costruttore
     * della superclasse {@link Node} e avvalora l'attributo
     * {@code predictedClassValue} come media dei valori dell'attributo di
     * classe che ricadono nella partizione (ossia la porzione di
     * {@code trainingSet} compresa tra {@code beginExampleIndex} e
     * {@code endExampleIndex}).
     *
     * @param trainingSet       training set complessivo
     * @param beginExampleIndex indice iniziale del sotto-insieme di training
     *                          coperto dalla foglia
     * @param endExampleIndex   indice finale del sotto-insieme di training coperto
     *                          dalla foglia
     */
    protected LeafNode(Data trainingSet, int beginExampleIndex, int endExampleIndex) {
        super(trainingSet, beginExampleIndex, endExampleIndex);

        double sum = 0;
        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            sum += trainingSet.getClassValue(i);
        }
        this.predictedClassValue = sum / (endExampleIndex - beginExampleIndex + 1);
    }

    /**
     * Restituisce il valore di classe predetto nella foglia corrente.
     *
     * @return valore del membro {@code predictedClassValue}
     */
    protected Double getPredictedClassValue() {
        return predictedClassValue;
    }

    /**
     * Restituisce il numero di split originanti dal nodo foglia, che è
     * sempre pari a {@code 0} in quanto una foglia non ha figli.
     *
     * @return costante {@code 0}
     */
    protected int getNumberOfChildren() {
        return 0;
    }

    /**
     * Invoca il metodo {@code toString()} della superclasse, anteponendo
     * il prefisso {@code "LEAF : class="} seguito dal valore di classe
     * predetto dalla foglia.
     *
     * @return rappresentazione testuale del nodo foglia
     */
    public String toString() {
        return "LEAF : class=" + predictedClassValue + " " + super.toString();
    }

}
