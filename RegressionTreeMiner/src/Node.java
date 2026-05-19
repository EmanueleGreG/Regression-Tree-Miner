public abstract class Node {
    private static int idNodeCount = 0; // contatore dei nodi generati nell'albero
    private int idNode; // identificativo numerico del nodo
    private int beginExampleIndex; // indice nell'array del training set del primo esempio coperto dal nodo corrente
    private int endExampleIndex; /* indice nell'array del training set dell'ultimo
                            esempio coperto dal nodo corrente. beginExampleIndex e endExampleIndex individuano
                            un sotto-insieme di training.
                            */
    private double variance; // valore dello SSE calcolato, rispetto all'attributo di classe, nel sotto-insieme di training del nodo

    protected Node(Data trainingSet, int beginExampleIndex, int endExampleIndex) {

        this.idNode = idNodeCount++;
        this.beginExampleIndex = beginExampleIndex;
        this.endExampleIndex = endExampleIndex;

        double sum = 0;

        for (int i=beginExampleIndex;i<=endExampleIndex;i++) {
            sum += trainingSet.getClassValue(i);
        }

        double mean = sum / (endExampleIndex - beginExampleIndex + 1);

        double sse = 0;

        for (int i=beginExampleIndex;i<=endExampleIndex;i++) {
            double diff = trainingSet.getClassValue(i) - mean;
            sse += diff*diff;
        }

        this.variance = sse;
    }

    public int getIdNode() {
        return idNode;
    }

    public int getBeginExampleIndex() {
        return beginExampleIndex;
    }

    public int getEndExampleIndex() {
        return endExampleIndex;
    }

    public double getVariance() {
        return variance;
    }

    public abstract int getNumberOfChildren();

    public String toString() {
        
        String result = "Nodo: [Examples:" + beginExampleIndex + "-" + endExampleIndex + "] variance:" + variance;
        return result;
    }
}
