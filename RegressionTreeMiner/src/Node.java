public abstract class Node {
    static int idNodeCount = 0; // contatore dei nodi generati nell'albero
    int idNode; // identificativo numerico del nodo
    int beginExampleIndex; // indice nell'array del training set del primo esempio coperto dal nodo corrente
    int endExampleIndex; /* indice nell'array del training set dell'ultimo
                            esempio coperto dal nodo corrente. beginExampleIndex e endExampleIndex individuano
                            un sotto-insieme di training.
                            */
    double variance; // valore dello SSE calcolato, rispetto all'attributo di classe, nel sotto-insieme di training del nodo

    Node(Data trainingSet, int beginExampleIndex, int endExampleIndex) {

        this.idNode = idNodeCount++;
        this.beginExampleIndex = beginExampleIndex;
        this.endExampleIndex = endExampleIndex;

        double sum = 0;

        for (int i=beginExampleIndex;i<=endExampleIndex;i++) {
            sum += trainingSet.getClassValue(i);
        }

        double mean = sum / (endExampleIndex - beginExampleIndex + 1);

        double sse;

        for (int i=beginExampleIndex;i<=endExampleIndex;i++) {
            double diff = trainingSet.getClassValue(i) - mean;
            sse = diff*diff;
        }

        this.variance = sse;
    }

    int getIdNode() {
        return idNode;
    }

    int getBeginExampleIndex() {
        return beginExampleIndex;
    }

    int getEndExampleIndex() {
        return endExampleIndex;
    }

    double getVariance() {
        return variance;
    }

    /*   -- DA FARE DOPO -- 
        abstract int getNumberOfChildren() {

        }
    */

    public String toString() {
        String result;

        result = Integer.toString(beginExampleIndex) + Integer.toString(endExampleIndex) + Double.toString(variance);

        return result;
    }
}
