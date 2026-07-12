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
public class ContinuousNode extends SplitNode {

    /**
	 * Costruttore di classe. Invoca il costruttore della superclasse.
	 *
	 * @param trainingSet       training set complessivo
	 * @param beginExampleIndex indice iniziale del sotto-insieme di training
	 * @param endExampleIndex   indice finale del sotto-insieme di training
	 * @param attribute         attributo indipendente sul quale si definisce lo
	 *                          split
     * ? DOVREMMO AGGIUNGERE ALTRE COSE IN QUESTO METODO ?
	 */
    protected ContinuousNode(Data trainingSet, int beginExampelIndex, int endExampleIndex, ContinuousAttribute attribute) {
        super(trainingSet, beginExampelIndex, endExampleIndex, attribute);
    }


    /**
	 * Implementazione del metodo astratto necessario a generare le informazioni 
     * necessarie per ciascuno degli split candidati e popolare il Set {@code mapSplit}.
	 *
	 * @param trainingSet       training set complessivo
	 * @param beginExampelIndex indice iniziale del sotto-insieme di training
	 * @param endExampleIndex   indice finale del sotto-insieme di training
	 * @param attribute         attributo indipendente sul quale si definisce lo
	 *                          split
	 */
	protected void setSplitInfo(Data trainingSet,int beginExampleIndex, int endExampleIndex, Attribute attribute){
		//Update mapSplit defined in SplitNode -- contiene gli indici del partizionamento
		Double currentSplitValue = (Double)trainingSet.getExplanatoryValue(beginExampleIndex,attribute.getIndex());
		double bestInfoVariance = 0;
		List <SplitInfo> bestMapSplit = null;
		
		for(int i = beginExampleIndex + 1;i <= endExampleIndex;i++){
			Double value=(Double)trainingSet.getExplanatoryValue(i,attribute.getIndex());
			if(value.doubleValue()!= currentSplitValue.doubleValue()){
			//	System.out.print(currentSplitValue +" var ");
				double localVariance = new LeafNode(trainingSet, beginExampleIndex,i-1).getVariance();
				double candidateSplitVariance=localVariance;

				localVariance = new LeafNode(trainingSet, i,endExampleIndex).getVariance();
				candidateSplitVariance += localVariance;
				//System.out.println(candidateSplitVariance);
				if(bestMapSplit == null){
					bestMapSplit = new ArrayList<SplitInfo>();
					bestMapSplit.add(new SplitInfo(currentSplitValue, beginExampleIndex, i-1,0,"<="));
					bestMapSplit.add(new SplitInfo(currentSplitValue, i, endExampleIndex,1,">"));
					bestInfoVariance=candidateSplitVariance;
				}
				else{		
											
					if(candidateSplitVariance<bestInfoVariance){
						bestInfoVariance = candidateSplitVariance;
						bestMapSplit.set(0, new SplitInfo(currentSplitValue, beginExampleIndex, i-1,0,"<="));
						bestMapSplit.set(1, new SplitInfo(currentSplitValue, i, endExampleIndex,1,">"));
					}
				}
				currentSplitValue = value;
			}
		}

		mapSplit = bestMapSplit;
		//rimuovo split inutili (che includono tutti gli esempi nella stessa partizione)
		
		if((mapSplit.get(1).getBeginindex() == mapSplit.get(1).getEndIndex())){
			mapSplit.remove(1);
		}
		
	}


    /**
	 * Implementazione del metodo astratto che modella la condizione di test del nodo di split.
	 * Ad ogni valore di test corrisponde un ramo dello split.
	 *
	 * @param value valore dell'attributo che si vuole testare rispetto a tutti gli
	 *              split
	 * @return identificativo del ramo (indice in {@code mapSplit.get()})
	 *         selezionato dal test
	 */
    protected int testCondition(Object value) {
        int id = -1;
        for (int i = 0; i < mapSplit.size(); i++) {
            if (value.equals(mapSplit.get(i).getSplitValue())) {
                i = id;
                break;
            }

        }
        return id;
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
