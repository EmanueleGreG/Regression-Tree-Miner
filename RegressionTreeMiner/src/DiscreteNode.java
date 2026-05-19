public class DiscreteNode extends SplitNode {

    // Istanzia un oggetto invocando il costruttore della superclasse con il parametro attribute
    public DiscreteNode(Data trainingSet, int beginExampleIndex, int endExampleIndex, DiscreteAttribute attribute) {
        super(trainingSet, beginExampleIndex, endExampleIndex, attribute);
    }

    /* Comportamento (Implementazione da class abstract): istanzia oggetti SpliInfo (definita come inner
    class in Splitnode) con ciascuno dei valori discreti dell’attributo relativamente al sotto-insieme di training
    corrente (ossia la porzione di trainingSet compresa tra beginExampelIndex e endExampelIndex), quindi
    popola l'array c mapSplit[] con tali oggetti. 
    */
    public void setSplitInfo(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
        int dim = 1;

        // Conto il numero di valori distinti nella partizione [beginExampleIndex, endExampleIndex] 
        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            if (i == endExampleIndex) {
                break;
            }
            Attribute value = (Attribute)trainingSet.getExplanatoryValue(i, attribute.getIndex());
            Attribute nextValue = (Attribute)trainingSet.getExplanatoryValue(i + 1, attribute.getIndex());

            System.out.println("value: " + value);
            System.out.println("nextValue: " + nextValue);

            if (value != nextValue) {
                dim++;
            }
        }
        
        System.out.println("setSplitInfo dimensione: " + dim);

        /* Istanzio un numero di oggetti di tipo SplitInfo pari a quanti valori distinti ho trovato 
           nella partizione [beginExampleIndex, endExampleIndex] 
        */
        mapSplit = new SplitInfo[dim];

        int j = 0;
        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            Object value = trainingSet.getExplanatoryValue(i, attribute.getIndex());

            if (i == endExampleIndex) {
                this.mapSplit[j] = new SplitInfo(value, beginExampleIndex, i, j);
            } else {
                Object nextValue = trainingSet.getExplanatoryValue(i + 1, attribute.getIndex());
                if (value != nextValue) {
                    this.mapSplit[j] = new SplitInfo(value, beginExampleIndex, i, j);
                    j++;
                    beginExampleIndex = i + 1;
                }
            }
        }
    }

    /* Comportamento (Implementazione da class abstract): effettua il confronto del valore in input
    rispetto al valore contenuto nell’attributo splitValue di ciascuno degli oggetti SplitInfo collezionati in
    mapSplit[] e restituisce l'identificativo dello split (indice della posizione nell’array mapSplit) con cui
    il test è positivo  */
    public int testCondition(Object value) {
        int id = -1;
        for (int i = 0; i < mapSplit.length; i++) {
            if (value.equals(mapSplit[i].getSplitValue())) {
                id = i;
                break;
            }
        }

        return id;
    }

    // Comportamento: invoca il metodo della superclasse specializzandolo per discreti
    public String toString() {
        return super.toString();
    }
}
