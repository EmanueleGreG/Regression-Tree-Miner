package database;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Classe che modella una singola transazione (tupla) letta dalla base di
 * dati, ovvero una riga di una tabella. I valori dei singoli campi della
 * tupla sono memorizzati, nell'ordine delle colonne, in una lista di
 * oggetti {@code Object}, così da poter accogliere sia valori testuali
 * ({@code String}, per gli attributi discreti) sia valori numerici
 * ({@code Double}, per gli attributi continui). La classe rappresenta il
 * corrispettivo, lato base di dati, di una riga della matrice degli esempi
 * usata dalla classe {@link data.Data}. Implementa
 * {@code Comparable<Example>} per consentire il confronto lessicografico
 * tra transazioni e {@code Iterable<Object>} per l'iterazione sui valori
 * dei campi. Gli oggetti di questa classe sono istanziati e popolati da
 * {@link TableData#getTransazioni(String)}.
 */
public class Example implements Comparable<Example>, Iterable<Object> {

    /**
     * Lista ordinata dei valori dei campi della transazione. Ogni elemento
     * corrisponde al valore di una colonna, nell'ordine dello schema della
     * tabella.
     */
    private List<Object> example = new ArrayList<Object>();
    /**
     * Aggiunge un valore in coda alla transazione, ovvero come valore del
     * campo successivo rispetto a quelli già presenti.
     *
     * @param o valore del campo da aggiungere alla transazione
     */
    protected void add(Object o) {
        example.add(o);
    }

    /**
     * Restituisce il valore del campo in posizione {@code i} della
     * transazione.
     *
     * @param i indice del campo nella transazione
     * @return valore del campo corrispondente all'indice specificato
     */
    public Object get(int i) {
        return example.get(i);
    }

    /**
     * Confronta questa transazione con quella passata in input secondo
     * l'ordine lessicografico: i campi vengono scanditi in ordine e, al
     * primo campo in cui i due valori differiscono, viene restituito
     * l'esito del confronto tra tali valori. Se tutti i campi coincidono
     * le due transazioni sono considerate uguali.
     *
     * @param ex transazione da confrontare con quella corrente
     * @return 0 se le transazioni sono uguali, un valore negativo o positivo
     *         a seconda dell'esito del confronto sul primo campo differente
     */
    @SuppressWarnings("unchecked")
    public int compareTo(Example ex) {
        if (this.example.size() != ex.example.size()) {
            throw new IllegalArgumentException("Le transazioni hanno un numero di campi diverso: " + this.example.size() + "vs" + ex.example.size());
        }

        int i = 0;
        for (Object o : ex.example) {
            if (!o.equals(this.example.get(i)))
                return ((Comparable<Object>) o).compareTo(example.get(i));
            i++;
        }
        return 0;
    }

    /**
     * Concatena in un oggetto {@code String} i valori di tutti i campi della
     * transazione, separati da uno spazio, e restituisce la stringa finale.
     *
     * @return rappresentazione testuale della transazione
     */
    public String toString() {
        String str = "";
        for (Object o : example)
            str += o.toString() + " ";
        return str;
    }

    /**
     * Restituisce un iteratore sui valori dei campi della transazione.
     * <p>
     * Nota: nella versione fornita dal docente questo metodo non è
     * implementato e restituisce {@code null}. Il metodo non viene invocato
     * dal resto del progetto; qualora si renda necessaria l'iterazione
     * diretta su un {@code Example}, andrà completato restituendo
     * {@code example.iterator()}.
     *
     * @return iteratore sui valori dei campi della transazione
     */
    @Override
    public Iterator<Object> iterator() {
        return example.iterator();
    }

}