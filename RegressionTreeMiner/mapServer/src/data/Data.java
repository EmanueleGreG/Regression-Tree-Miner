package data;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;

import database.*;

import java.util.List;
import java.util.LinkedList;

/**
 * Classe che modella il training set, ovvero l'insieme degli esempi su cui
 * verrà appreso l'albero di regressione. La classe si occupa di caricare
 * schema ed esempi da una tabella della base di dati relazionale, di
 * memorizzarli in una lista di oggetti {@link database.Example} e di fornire
 * i metodi di accesso e ordinamento richiesti dalle altre classi del progetto.
 */
public final class Data {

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
	 * Costruttore di classe. Apre la connessione alla base di dati e carica da
	 * essa lo schema e gli esempi di addestramento, popolando i membri
	 * {@code explanatorySet}, {@code classAttribute}, {@code data} e
	 * {@code numberOfExamples}. Gli attributi indipendenti corrispondono alle
	 * colonne della tabella a eccezione dell'ultima, che modella l'attributo di
	 * classe. La connessione viene chiusa al termine, anche in caso di errore.
	 *
	 * @param tableName nome della tabella contenente il training set
	 * @throws TrainingDataException se la connessione al database fallisce, la
	 *                               tabella non esiste, ha meno di due colonne,
	 *                               ha zero tuple, l'attributo corrispondente
	 *                               all'ultima colonna non è numerico, oppure si
	 *                               verifica un errore nell'esecuzione delle
	 *                               interrogazioni SQL; l'eventuale eccezione
	 *                               originaria ne è la causa (wrap)
	 */
	public Data(String tableName) throws TrainingDataException {

		DbAccess db = new DbAccess();

		try {
			// Creazione della connessione con il DB
			db.initConnection();
			TableData tData = new TableData(db);

			// Ricavo il TableSchema
			TableSchema tSchema = new TableSchema(db, tableName);

			// Controllo| tabella inesistente
			if (tSchema.getNumberOfAttributes() == 0) {
				throw new TrainingDataException("Table " + tableName + " does not exist");
			}
			// Controllo| tabella ha meno di 2 colonne
			if (tSchema.getNumberOfAttributes() < 2) {
				throw new TrainingDataException("Table " + tableName + " has fewer than 2 columns");
			}
			int lastColumn = tSchema.getNumberOfAttributes() - 1;

			// Controllo| ultima colonna non numerica
			if (!(tSchema.getColumn(lastColumn).isNumber())) {
				throw new TrainingDataException("Last attribute " + tSchema.getColumn(lastColumn).getColumnName()
						+ " of table " + tableName + " is not numeric");
			}

			// Caricare gli attributi Discreti e Continui sul Dataset
			for (int i = 0; i < lastColumn; i++) {
				if (tSchema.getColumn(i).isNumber()) {
					explanatorySet.add(new ContinuousAttribute(tSchema.getColumn(i).getColumnName(), i));
				} else {
					Set<String> discreteValues = new TreeSet<>();
					for (Object o : tData.getDistinctColumnValues(tableName, tSchema.getColumn(i))) {
						discreteValues.add((String) o);
					}
					explanatorySet.add(new DiscreteAttribute(tSchema.getColumn(i).getColumnName(), i, discreteValues));
				}
			}
			classAttribute = new ContinuousAttribute(tSchema.getColumn(lastColumn).getColumnName(), lastColumn);

			// Caricare gli esempi sul Dataset
			// addAll aggiunge gli elementi della LinkedList nell'ArrayList data. Il codice ha un approccio posizionale
			data.addAll(tData.getTransazioni(tableName));

			// Definire il numero di esempi
			numberOfExamples = data.size();

		} catch (DatabaseConnectionException | SQLException | EmptySetException e) {
			throw new TrainingDataException(e);
		} finally {
			db.closeConnection();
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
	 * @return cardinalità della lista {@code explanatorySet}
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
	public Double getClassValue(int exampleIndex) {
		return (Double) data.get(exampleIndex).get(explanatorySet.size());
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
		return data.get(exampleIndex).get(attributeIndex);
	}

	/**
	 * Restituisce l'oggetto {@link Attribute} indicizzato da {@code index}
	 * nella lista {@code explanatorySet}.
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
	ContinuousAttribute getClassAttribute() {
		return classAttribute;
	}

	/**
	 * Legge i valori di tutti gli attributi per ogni esempio della lista
	 * {@code data} e li concatena in un oggetto {@code String} che viene
	 * restituito come risultato finale in forma di sequenza di righe testuali.
	 *
	 * @return rappresentazione testuale del training set
	 */
	public String toString() {
		String value = "";
		for (int i = 0; i < numberOfExamples; i++) {
			for (int j = 0; j < explanatorySet.size(); j++)
				value += data.get(i).get(j) + ",";

			value += data.get(i).get(explanatorySet.size()) + "\n";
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
	 * {@code j} all'interno della lista {@code data}. Essendo ogni esempio
	 * modellato da un oggetto {@link database.Example}, lo scambio avviene
	 * sui riferimenti alle due tuple, senza necessità di scambiare i singoli
	 * campi.
	 *
	 * @param i indice del primo esempio
	 * @param j indice del secondo esempio
	 */
	private void swap(int i, int j) {
		Example temp;
		temp = data.get(i);
		data.set(i, data.get(j));
		data.set(j, temp);

	}

	/**
	 * Partiziona la porzione [{@code inf}, {@code sup}] della lista
	 * {@code data} rispetto a un elemento pivot e restituisce il punto di
	 * separazione, per un attributo discreto. Metodo di supporto per il
	 * quicksort.
	 *
	 * @param attribute attributo discreto rispetto al quale partizionare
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
	 * Partiziona la porzione [{@code inf}, {@code sup}] della lista
	 * {@code data} rispetto a un elemento pivot e restituisce il punto di
	 * separazione, per un attributo continuo. Metodo di supporto per il
	 * quicksort.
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
}
