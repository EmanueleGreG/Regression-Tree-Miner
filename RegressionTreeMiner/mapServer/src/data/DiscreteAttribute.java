package data;

import java.util.Set;
import java.util.Iterator;
import java.util.TreeSet;

/**
 * Classe concreta che modella un attributo a valori discreti estendendo la
 * superclasse {@link Attribute}. Un attributo discreto è caratterizzato,
 * oltre che da nome e indice ereditati dalla superclasse, da un insieme
 * finito di valori che può assumere, memorizzati in un insieme ordinato di
 * stringhe.
 */

public final class DiscreteAttribute extends Attribute implements Iterable<String> {

    private static final long serialVersionUID = 1L;
	/**
     * Set di oggetti {@code String}, uno per ciascun valore discreto che
     * l'attributo può assumere.
     */
    private Set<String> values = new TreeSet<>(); // order by asc

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Attribute} e avvalora il Set {@code values} con i valori
     * discreti passati in input.
     *
     * @param name   nome simbolico dell'attributo
     * @param index  identificativo numerico dell'attributo
     * @param values insieme contenente i valori discreti ammissibili
     */
    DiscreteAttribute(String name, int index, Set<String> values) {
        super(name, index);
        this.values = values;
    }

    /**
     * Restituisce il numero di valori distinti che l'attributo può assumere.
     *
     * @return cardinalità del Set {@code values}
     */
    protected int getNumberOfDistinctValues() {
        return values.size();
    }

    /**
     * Itera il Set {@code values} restituendo i valori discreti memorizzati
     * in esso, in ordine crescente.
     *
     * @return iteratore sui valori discreti dell'attributo
     */
    @Override
    public Iterator<String> iterator() {
        return values.iterator();
    }

}
