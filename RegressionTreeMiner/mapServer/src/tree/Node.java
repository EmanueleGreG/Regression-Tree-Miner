package tree;

import java.io.Serializable;

import data.*;

/**
 * Classe astratta che modella l'astrazione dell'entità nodo (fogliare o
 * intermedio) dell'albero di decisione. Un nodo è caratterizzato da un
 * identificativo numerico, dagli indici estremi del sotto-insieme di
 * training che copre e dal valore di varianza (SSE) calcolato rispetto
 * all'attributo di classe in quel sotto-insieme. Le sottoclassi
 * {@link SplitNode} e {@link LeafNode} specializzano questa astrazione
 * rispettivamente per nodi intermedi (di split) e per nodi fogliari.
 */
public abstract class Node implements Serializable {
    private static final long serialVersionUID = 1L;

	/** Contatore dei nodi generati nell'albero. */
    private static int idNodeCount = 0;

    /** Identificativo numerico del nodo. */
    private int idNode;

    /**
     * Indice nell'array del training set del primo esempio coperto dal
     * nodo corrente.
     */
    private int beginExampleIndex;

    /**
     * Indice nell'array del training set dell'ultimo esempio coperto dal
     * nodo corrente. {@code beginExampleIndex} e {@code endExampleIndex}
     * individuano un sotto-insieme di training.
     */
    private int endExampleIndex;

    /**
     * Valore dello SSE calcolato, rispetto all'attributo di classe, nel
     * sotto-insieme di training del nodo.
     */
    private double variance;

    /**
     * Costruttore di classe. Avvalora gli attributi primitivi del nodo,
     * inclusa la varianza che viene calcolata come SSE dell'attributo da
     * predire nel sotto-insieme di training coperto dal nodo.
     *
     * @param trainingSet       oggetto {@link Data} contenente il training set
     *                          completo
     * @param beginExampleIndex indice del primo esempio coperto dal nodo
     * @param endExampleIndex   indice dell'ultimo esempio coperto dal nodo
     */
    protected Node(Data trainingSet, int beginExampleIndex, int endExampleIndex) {

        this.idNode = idNodeCount++;
        this.beginExampleIndex = beginExampleIndex;
        this.endExampleIndex = endExampleIndex;

        double sum = 0;

        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            sum += trainingSet.getClassValue(i);
        }

        double mean = sum / (endExampleIndex - beginExampleIndex + 1);

        double sse = 0;

        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            double diff = trainingSet.getClassValue(i) - mean;
            sse += diff * diff;
        }

        this.variance = sse;
    }

    /**
     * Restituisce l'identificativo numerico del nodo.
     *
     * @return valore del membro {@code idNode}
     */
    protected int getIdNode() {
        return idNode;
    }

    /**
     * Restituisce l'indice del primo esempio del sotto-insieme coperto
     * dal nodo, rispetto al training set complessivo.
     *
     * @return valore del membro {@code beginExampleIndex}
     */
    protected int getBeginExampleIndex() {
        return beginExampleIndex;
    }

    /**
     * Restituisce l'indice dell'ultimo esempio del sotto-insieme coperto
     * dal nodo, rispetto al training set complessivo.
     *
     * @return valore del membro {@code endExampleIndex}
     */
    protected int getEndExampleIndex() {
        return endExampleIndex;
    }

    /**
     * Restituisce il valore dello SSE dell'attributo da predire calcolato
     * nel sotto-insieme di training del nodo corrente.
     *
     * @return valore del membro {@code variance}
     */
    protected double getVariance() {
        return variance;
    }

    /**
     * Metodo astratto che restituisce il numero di nodi figli originati
     * dal nodo corrente. L'implementazione concreta differisce tra nodi
     * di split (che generano un figlio per ogni split prodotto) e nodi
     * foglia (che non hanno figli).
     *
     * @return numero di nodi figli del nodo corrente
     */
    protected abstract int getNumberOfChildren();

    /**
     * Concatena in un oggetto {@code String} i valori di
     * {@code beginExampleIndex}, {@code endExampleIndex} e {@code variance}
     * e restituisce la stringa finale.
     *
     * @return rappresentazione testuale del nodo
     */
    public String toString() {

        String result = "Nodo: [Examples:" + beginExampleIndex + "-" + endExampleIndex + "] variance:" + variance;
        return result;
    }
}
