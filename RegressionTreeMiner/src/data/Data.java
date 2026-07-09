package data;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

import database.Example;

import java.util.List;
import java.util.LinkedList;

/**
 * Classe che modella il training set, ovvero l'insieme degli esempi su cui
 * verrà appreso l'albero di regressione. La classe si occupa di leggere il
 * training set da file (formato testuale con sezioni {@code @schema},
 * {@code @desc}, {@code @target}, {@code @data}), di memorizzarlo in una
 * matrice nXm di tipo {@code Object} e di fornire i metodi di accesso e
 * ordinamento richiesti dalle altre classi del progetto.
 */
public class Data {

	/**
	 * Lista degli esempi (transazioni) che compongono il training set. Ogni
	 * elemento è un oggetto {@link database.Example} che modella una tupla
	 * letta dalla tabella della base di dati, e i cui campi corrispondono, nel
	 * medesimo ordine, agli attributi dello schema.
	 */
	private List<Example> data = new ArrayList<Example>();

	/** Cardinalità del training set (numero di esempi). */
	private int numberOfExamples;

	/**
	 * Lista di oggetti di tipo {@link Attribute} per rappresentare gli
	 * attributi indipendenti. Gli attributi possono essere sia discreti
	 * ({@link DiscreteAttribute}) che continui ({@link ContinuousAttribute}).
	 */
	private List<Attribute> explanatorySet = new LinkedList<Attribute>();

	/**
	 * Oggetto per modellare l'attributo di classe (target). L'attributo di
	 * classe è un attributo numerico.
	 */
	private ContinuousAttribute classAttribute;

	/**
	 * Costruttore di classe. Legge il training set da file e popola gli
	 * attributi della classe: {@code explanatorySet}, {@code classAttribute},
	 * {@code numberOfExamples} e la matrice {@code data[][]}. Il file deve
	 * rispettare il formato con header {@code @schema}, righe {@code @desc}
	 * per gli attributi indipendenti, una riga {@code @target} per l'attributo
	 * di classe e una riga {@code @data} che precede gli esempi.
	 *
	 * @param fileName percorso del file contenente il training set
	 * @throws TrainingDataException se l'acquisizione del training set fallisce
	 *                               (file inesistente, schema mancante, set vuoto o
	 *                               privo di target)
	 */
	public Data(String fileName) throws TrainingDataException {

		File inFile = new File(fileName);

		Scanner sc = null;
		try {
			sc = new Scanner(inFile);

			String line = sc.nextLine();

			// Controlla che @schema ci sia
			if (!line.contains("@schema")) {
				throw new TrainingDataException("Lo schema non é presente nel Training set");
			}
			String s[] = line.split(" ");

			// popolare explanatory Set
			// @schema 4

			short iAttribute = 0;
			line = sc.nextLine();
			boolean notTarget = true;
			while (!line.contains("@data")) {
				s = line.split(" ");
				if (s[0].equals("@desc")) {
					// aggiungo l'attributo allo spazio descrittivo controllando se sia discreto
					// (con valori) o continuo (senza valori)

					if (s.length > 2) {
						Set<String> discreteValues = new TreeSet<>(Arrays.asList(s[2].split(",")));
						explanatorySet.add(new DiscreteAttribute(s[1], iAttribute, discreteValues));
					} else {
						explanatorySet.add(new ContinuousAttribute(s[1], iAttribute));
					}

				} else if (s[0].equals("@target")) {
					notTarget = false;
					classAttribute = new ContinuousAttribute(s[1], iAttribute);
				}

				iAttribute++;
				line = sc.nextLine();

			}

			// controlla che target esista
			if (notTarget) {
				throw new TrainingDataException("training set privo di variabile target numerica");
			}

			// avvalorare numero di esempi
			// @data 167
			numberOfExamples = Integer.valueOf(line.split(" ")[1]);

			// controlla che gli esempi di @data non siano 0
			if (numberOfExamples == 0) {
				throw new TrainingDataException("Training set vuoto");
				// controlla se ci siano degli esempi effettivi nel training set
			} else if (!sc.hasNextLine()) {
				throw new TrainingDataException("Training set vuoto. Attenzione! @data " + numberOfExamples);
			}

			// popolare data
			data = new Object[numberOfExamples][explanatorySet.size() + 1];
			short iRow = 0;
			while (sc.hasNextLine()) {
				line = sc.nextLine();
				// gli attributi indipendenti possono essere discreti o
				// continui: ogni valore viene memorizzato come String se
				// l'attributo e' discreto, come Double se e' continuo.
				s = line.split(","); // E,E,5,4, 0.28125095
				for (short jColumn = 0; jColumn < s.length - 1; jColumn++) {
					if (explanatorySet.get(jColumn) instanceof ContinuousAttribute) {
						data[iRow][jColumn] = Double.valueOf(s[jColumn]);
					} else if (explanatorySet.get(jColumn) instanceof DiscreteAttribute) {
						data[iRow][jColumn] = s[jColumn];
					}
				}
				// ultimo valore é target clas, sará sempre numerico
				data[iRow][s.length - 1] = Double.valueOf(s[s.length - 1]);
				iRow++;

			}

		} catch (FileNotFoundException e) {
			throw new TrainingDataException(e.toString());
		} finally {
			if (sc != null) {
				sc.close();
			}
		}
	}

	/**
	 * Restituisce il numero di esempi presenti nel training set.
	 *
	 * @return valore del membro {@code numberOfExamples}
	 */
	public int getNumberOfExamples() {
		return numberOfExamples;
	}

	/**
	 * Restituisce il numero di attributi indipendenti del training set.
	 *
	 * @return lunghezza del Set {@code explanatorySet}
	 */
	public int getNumberOfExplanatoryAttributes() {
		return explanatorySet.size();
	}

	/**
	 * Restituisce il valore dell'attributo di classe per l'esempio indicato.
	 *
	 * @param exampleIndex indice dell'esempio nel training set
	 * @return valore numerico dell'attributo di classe per l'esempio
	 */
	public double getClassValue(int exampleIndex) {
		return (Double) data[exampleIndex][explanatorySet.size()];
	}

	/**
	 * Restituisce il valore dell'attributo indicizzato da {@code attributeIndex}
	 * per l'esempio indicato da {@code exampleIndex}.
	 *
	 * @param exampleIndex   indice dell'esempio nel training set
	 * @param attributeIndex indice dell'attributo nello schema
	 * @return valore dell'attributo per l'esempio specificato
	 */
	public Object getExplanatoryValue(int exampleIndex, int attributeIndex) {
		return data[exampleIndex][attributeIndex];
	}

	/**
	 * Restituisce l'oggetto {@link Attribute} indicizzato da {@code index}
	 * nel Set {@code explanatorySet}.
	 *
	 * @param index posizione dell'attributo nello schema
	 * @return oggetto attributo indipendente corrispondente
	 */
	public Attribute getExplanatoryAttribute(int index) {
		return explanatorySet.get(index);
	}

	/**
	 * Restituisce l'oggetto corrispondente all'attributo di classe.
	 *
	 * @return riferimento al membro {@code classAttribute}
	 */
	public ContinuousAttribute getClassAttribute() {
		return classAttribute;
	}

	/**
	 * Legge i valori di tutti gli attributi per ogni esempio dalla matrice
	 * {@code data[][]} e li concatena in un oggetto {@code String} che viene
	 * restituito come risultato finale in forma di sequenza di righe testuali.
	 *
	 * @return rappresentazione testuale del training set
	 */
	public String toString() {
		String value = "";
		for (int i = 0; i < numberOfExamples; i++) {
			for (int j = 0; j < explanatorySet.size(); j++)
				value += data[i][j] + ",";

			value += data[i][explanatorySet.size()] + "\n";
		}
		return value;
	}

	/**
	 * Ordina la porzione di training set compresa tra {@code beginExampleIndex}
	 * e {@code endExampleIndex} rispetto all'attributo indicato. L'ordinamento
	 * è realizzato tramite algoritmo quicksort.
	 *
	 * @param attribute         attributo rispetto al quale ordinare
	 * @param beginExampleIndex indice del primo esempio della porzione da ordinare
	 * @param endExampleIndex   indice dell'ultimo esempio della porzione da
	 *                          ordinare
	 */
	public void sort(Attribute attribute, int beginExampleIndex, int endExampleIndex) {
		quicksort(attribute, beginExampleIndex, endExampleIndex);
	}

	/**
	 * Scambia l'esempio in posizione {@code i} con l'esempio in posizione
	 * {@code j} all'interno della matrice {@code data[][]}.
	 *
	 * @param i indice del primo esempio
	 * @param j indice del secondo esempio
	 */
	private void swap(int i, int j) {
		Object temp;
		for (int k = 0; k < getNumberOfExplanatoryAttributes() + 1; k++) {
			temp = data[i][k];
			data[i][k] = data[j][k];
			data[j][k] = temp;
		}

	}

	/**
	 * Partiziona il Set degli esempi rispetto a un elemento pivot e
	 * restituisce il punto di separazione. Metodo di supporto per il
	 * quicksort.
	 *
	 * @param attribute attributo rispetto al quale partizionare
	 * @param inf       estremo inferiore della porzione da partizionare
	 * @param sup       estremo superiore della porzione da partizionare
	 * @return indice del punto di separazione
	 */
	private int partition(DiscreteAttribute attribute, int inf, int sup) {
		int i, j;

		i = inf;
		j = sup;
		int med = (inf + sup) / 2;
		String x = (String) getExplanatoryValue(med, attribute.getIndex());
		swap(inf, med);

		while (true) {

			while (i <= sup && ((String) getExplanatoryValue(i, attribute.getIndex())).compareTo(x) <= 0) {
				i++;

			}

			while (((String) getExplanatoryValue(j, attribute.getIndex())).compareTo(x) > 0) {
				j--;

			}

			if (i < j) {
				swap(i, j);
			} else
				break;
		}
		swap(inf, j);
		return j;

	}

	/**
	 * Partiziona il Set degli esempi rispetto a un elemento pivot e
	 * restituisce il punto di separazione, per un attributo continuo. Metodo
	 * di supporto per il quicksort.
	 *
	 * @param attribute attributo continuo rispetto al quale partizionare
	 * @param inf       estremo inferiore della porzione da partizionare
	 * @param sup       estremo superiore della porzione da partizionare
	 * @return indice del punto di separazione
	 */
	private int partition(ContinuousAttribute attribute, int inf, int sup) {
		int i, j;

		i = inf;
		j = sup;
		int med = (inf + sup) / 2;
		Double x = (Double) getExplanatoryValue(med, attribute.getIndex());
		swap(inf, med);

		while (true) {

			while (i <= sup && ((Double) getExplanatoryValue(i, attribute.getIndex())).compareTo(x) <= 0) {
				i++;

			}

			while (((Double) getExplanatoryValue(j, attribute.getIndex())).compareTo(x) > 0) {
				j--;

			}

			if (i < j) {
				swap(i, j);
			} else
				break;
		}
		swap(inf, j);
		return j;

	}

	/**
	 * Algoritmo quicksort per l'ordinamento del training set rispetto a un
	 * attributo, usando come relazione d'ordine totale {@code <=}.
	 *
	 * @param attribute attributo rispetto al quale ordinare
	 * @param inf       estremo inferiore della porzione da ordinare
	 * @param sup       estremo superiore della porzione da ordinare
	 */
	private void quicksort(Attribute attribute, int inf, int sup) {

		if (sup >= inf) {

			int pos;

			if (attribute instanceof DiscreteAttribute)
				pos = partition((DiscreteAttribute) attribute, inf, sup);
			else
				pos = partition((ContinuousAttribute) attribute, inf, sup);

			if ((pos - inf) < (sup - pos + 1)) {
				quicksort(attribute, inf, pos - 1);
				quicksort(attribute, pos + 1, sup);
			} else {
				quicksort(attribute, pos + 1, sup);
				quicksort(attribute, inf, pos - 1);
			}

		}

	}

	/**
	 * Metodo {@code main} di test ausiliario. Carica il training set dal
	 * file {@code servo.dat}, ne stampa il contenuto e successivamente
	 * stampa il training set ordinato rispetto a ciascun attributo
	 * indipendente.
	 *
	 * @param args argomenti da riga di comando (non utilizzati)
	 * @throws TrainingDataException se il file di training set non viene trovato
	 */
	public static void main(String args[]) throws TrainingDataException {

		Data trainingSet = new Data("servo.dat");
		System.out.println(trainingSet);

		for (int jColumn = 0; jColumn < trainingSet.getNumberOfExplanatoryAttributes(); jColumn++) {
			System.out.println("ORDER BY " + trainingSet.getExplanatoryAttribute(jColumn).getName());
			trainingSet.quicksort(trainingSet.getExplanatoryAttribute(jColumn), 0,
					trainingSet.getNumberOfExamples() - 1);
			System.out.println(trainingSet);
		}
	}
}
