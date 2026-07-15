package tree;

import data.*;

/**
 * Classe concreta che modella un nodo di split relativo a un attributo
 * indipendente discreto, estendendo la superclasse {@link SplitNode}.
 * Per un attributo discreto, dal nodo di split si dipartono tanti rami
 * quanti sono i valori distinti che l'attributo assume nel sotto-insieme
 * di training coperto dal nodo.
 */
public final class DiscreteNode extends SplitNode {

    private static final long serialVersionUID = 1L;

	/**
     * Costruttore di classe. Istanzia un oggetto invocando il costruttore
     * della superclasse {@link SplitNode} con il parametro {@code attribute}.
     *
     * @param trainingSet       training set complessivo
     * @param beginExampleIndex indice iniziale del sotto-insieme di training
     * @param endExampleIndex   indice finale del sotto-insieme di training
     * @param attribute         attributo discreto sul quale si definisce lo split
     */
    protected DiscreteNode(Data trainingSet, int beginExampleIndex, int endExampleIndex, DiscreteAttribute attribute) {
        super(trainingSet, beginExampleIndex, endExampleIndex, attribute);
    }

    /**
     * Implementazione concreta del metodo astratto della superclasse.
     * Istanzia oggetti {@code SplitInfo} (inner class di {@link SplitNode})
     * con ciascuno dei valori discreti che l'attributo assume nel
     * sotto-insieme di training corrente (ossia la porzione di
     * {@code trainingSet} compresa tra {@code beginExampleIndex} e
     * {@code endExampleIndex}), quindi popola il Set {@code mapSplit}
     * con tali oggetti.
     *
     * @param trainingSet       training set complessivo
     * @param beginExampleIndex indice iniziale del sotto-insieme di training
     * @param endExampleIndex   indice finale del sotto-insieme di training
     * @param attribute         attributo discreto sul quale si definisce lo split
     */
    protected void setSplitInfo(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {

        int j = 0;
        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            Object value = trainingSet.getExplanatoryValue(i, attribute.getIndex());

            if (i == endExampleIndex) {
                this.mapSplit.add(new SplitInfo(value, beginExampleIndex, i, j));
            } else {
                Object nextValue = trainingSet.getExplanatoryValue(i + 1, attribute.getIndex());
                if (!value.equals(nextValue)) {
                    this.mapSplit.add(new SplitInfo(value, beginExampleIndex, i, j));
                    j++;
                    beginExampleIndex = i + 1;
                }
            }
        }
    }

    /**
     * Implementazione concreta del metodo astratto della superclasse.
     * Effettua il confronto del valore in input rispetto al valore
     * contenuto nell'attributo {@code splitValue} di ciascuno degli
     * oggetti {@code SplitInfo} collezionati in {@code mapSplit} e
     * restituisce l'identificativo dello split (indice della posizione
     * nel Set {@code mapSplit}) con cui il test è positivo.
     *
     * @param value valore discreto dell'attributo che si vuole testare
     * @return indice del ramo di split corrispondente, o {@code -1} se nessun ramo
     *         soddisfa il test
     */
    protected int testCondition(Object value) {
        int id = -1;
        for (int i = 0; i < mapSplit.size(); i++) {
            if (value.equals(mapSplit.get(i).getSplitValue())) {
                id = i;
                break;
            }
        }

        return id;
    }

    /**
     * Invoca il metodo {@code toString()} della superclasse,
     * specializzandolo per nodi di split a valori discreti tramite
     * l'aggiunta del prefisso {@code "DISCRETE "}.
     *
     * @return rappresentazione testuale del nodo di split discreto
     */
    public String toString() {
        return "DISCRETE " + super.toString();
    }
}
