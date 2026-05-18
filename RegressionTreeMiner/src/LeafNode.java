public class LeafNode extends Node {

    /// valore dell'attributo di classe espresso nella foglia corrente
    private Double predictedClassValue;

    /* istanzia un oggetto invocando il costruttore della superclasse e avvalora
       l'attributo predictedClassValue (come media dei valori dell’attributo di classe che ricadono nella partizione---
       ossia la porzione di trainingSet compresa tra beginExampelIndex e endExampelIndex ) */
    public LeafNode(Data trainingSet, int beginExampleIndex, int endExampleIndex){
        super(trainingSet, beginExampleIndex, endExampleIndex);

        double sum = 0;
        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            sum += trainingSet.getClassValue(i);
        }
        this.predictedClassValue = sum / (endExampleIndex - beginExampleIndex + 1);
    }

    //restituisce il valore del membro predictedClassValue
    public Double getPredictedClassValue(){
        return predictedClassValue;
    }

    //restituisce il numero di split originanti dal nodo foglia, ovvero 0.
    public int getNumberOfChildren(){
        return 0;
    }

    //invoca il metodo della superclasse e assegnando anche il valore di classe della foglia.
    public String toString(){
        return "LEAF : class=" + predictedClassValue + " " + super.toString();
    }

}
