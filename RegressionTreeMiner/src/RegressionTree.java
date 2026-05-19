public class RegressionTree {
		
	private Node root; // Radice del sottoalbero corrente
	private RegressionTree childTree[]; // Array di sotto-alberi originanti nel nodo root:vi è un elemento nell’array per ogni figlio del nodo

	private RegressionTree() {

	}

	public RegressionTree(Data trainingSet){
		
		learnTree(trainingSet,0,trainingSet.getNumberOfExamples()-1,trainingSet.getNumberOfExamples()*10/100);
	}

	/* verifica se il sotto-insieme corrente può essere coperto da un nodo foglia
	   controllando che il numero di esempi del training set compresi tra begin ed end sia minore uguale di
	   numberOfExamplesPerLeaf. */
	private boolean isLeaf(Data trainingSet, int begin, int end, int numberOfExamplesPerLeaf) {
		return (end - begin + 1) <= numberOfExamplesPerLeaf;
	}

	/* Per ciascun attributo indipendente istanzia il DiscreteNode associato e seleziona il
 	   nodo di split con minore varianza tra i DiscreteNode istanziati. Ordina la porzione di trainingSet corrente
	   (tra begin ed end) rispetto all’attributo indipendente del nodo di split selezionato. Restituisce il nodo
	   selezionato. */
	private SplitNode determineBestSplitNode(Data trainingSet, int begin, int end) {
		double min = Double.MAX_VALUE;
		int index = 0;
		SplitNode splitNode = null;
		SplitNode bestNode = null;

		for (int i = 0; i < trainingSet.getNumberOfExplanatoryAttributes(); i++) {
			splitNode = new DiscreteNode(trainingSet, begin, end, (DiscreteAttribute)trainingSet.getExplanatoryAttribute(i));
			
			if (splitNode.getVariance() < min) {
				min = splitNode.getVariance();
				index = i;
				bestNode = splitNode;
			}
		}

		/*  Ordina la porzione corrente [begin, end] rispetto all'attributo indipendente 
		    selezionato, la cui varianza e' minore */
		trainingSet.sort(trainingSet.getExplanatoryAttribute(index), begin, end);

		return bestNode;
	}

	/* genera un sotto-albero con il sotto-insieme di input istanziando un nodo
	   fogliare (isLeaf()) o un nodo di split. In tal caso determina il miglior nodo rispetto al sotto-insieme di
	   input (determineBestSplitNode()), ed a tale nodo esso associa un sotto-albero avente radice il nodo
	   medesimo (root) e avente un numero di rami pari il numero dei figli determinati dallo split (childTree[]).
	   Ricorsivamente ogni oggetto DecisionTree in childTree[] sarà re-invocato il metodo
	   learnTree() per l'apprendimento su un insieme ridotto del sotto-insieme attuale (begin... end). Nella
	   condizione in cui il nodo di split non origina figli, il nodo diventa fogliare. */
	private void learnTree(Data trainingSet,int begin, int end,int numberOfExamplesPerLeaf) {
		if (isLeaf(trainingSet, begin, end, numberOfExamplesPerLeaf)){
			//determina la classe che compare piu' frequentemente nella partizione corrente
			root=new LeafNode(trainingSet,begin,end);
		} else //split node
		{
			root = determineBestSplitNode(trainingSet, begin, end);
		
			if(root.getNumberOfChildren()>1) {
				childTree = new RegressionTree[root.getNumberOfChildren()];
				for (int i=0;i<root.getNumberOfChildren();i++){
					childTree[i] = new RegressionTree();
					SplitNode.SplitInfo info = ((SplitNode)root).getSplitInfo(i);
					childTree[i].learnTree(trainingSet, info.getBeginindex(), info.getEndIndex(), numberOfExamplesPerLeaf);
				}
			}
			else {
				root=new LeafNode(trainingSet,begin,end);
			}
		}
	}
		
	public void printTree(){
		System.out.println("********* TREE **********\n");
		System.out.println(toString());
		System.out.println("*************************\n");
	}
	
	public String toString(){
		String tree = root.toString()+"\n";
		
		if( root instanceof LeafNode){
		
		}
		else //split node
		{
			for(int i=0;i<childTree.length;i++)
				tree +=childTree[i];
		}
		return tree;
	}

	/* Scandisce ciascun ramo dell'albero completo dalla radice alla foglia concatenando
	   le informazioni dei nodi di split fino al nodo foglia. In particolare per ogni sotto-albero (oggetto
	   DecisionTree) in childTree[] concatena le informazioni del nodo root: se è di split discende
	   ricorsivamente l'albero per ottenere le informazioni del nodo sottostante (necessario per
	   ricostruire le condizioni in AND) di ogni ramo-regola, se è di foglia (leaf) termina
	   l'attraversamento visualizzando la regola.  */
	public void printRules() {
		System.out.println("********* RULES **********\n");
		printRules("");
		System.out.println("*************************\n");
	}

	/* Supporta il metodo public void printRules(). Concatena alle informazioni in
	   current del precedente nodo quelle del nodo root del corrente sotto-albero (oggetto DecisionTree): se il
	   nodo corrente è di split il metodo viene invocato ricorsivamente con current e le informazioni del nodo
	   corrente, se è di fogliare (leaf) visualizza tutte le informazioni concatenate. */
	public void printRules(String current) {
    if (root instanceof LeafNode) {
        System.out.println(current
			 + " ==> Class="
			 + ((LeafNode) root).getPredictedClassValue());
    } else {
        SplitNode splitRoot = (SplitNode) root;
        for (int i = 0; i < childTree.length; i++) {
            SplitNode.SplitInfo info = splitRoot.getSplitInfo(i);
            String condition = splitRoot.getAttribute().getName()
                             + info.getComparator()
                             + info.getSplitValue();
            String newCurrent = current.isEmpty() ? condition : current + " AND " + condition;
            childTree[i].printRules(newCurrent);
        }
    }
}
}
		
