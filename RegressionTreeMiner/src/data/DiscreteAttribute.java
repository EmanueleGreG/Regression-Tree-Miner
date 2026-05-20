package data;
/**
 * Classe concreta che modella un attributo a valori discreti estendendo la
 * superclasse {@link Attribute}. Un attributo discreto è caratterizzato,
 * oltre che da nome e indice ereditati dalla superclasse, da un insieme
 * finito di valori che può assumere, memorizzati in un array di stringhe.
 */
public class DiscreteAttribute extends Attribute {

    /**
     * Array di oggetti {@code String}, uno per ciascun valore discreto che
     * l'attributo può assumere.
     */
    private String values[];

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Attribute} e avvalora l'array {@code values[]} con i valori
     * discreti passati in input.
     *
     * @param name   nome simbolico dell'attributo
     * @param index  identificativo numerico dell'attributo
     * @param values array contenente i valori discreti ammissibili
     */
    public DiscreteAttribute(String name, int index, String values[]) {
        super(name, index);
        this.values = values;

    }

    /**
     * Restituisce il numero di valori distinti che l'attributo può assumere.
     *
     * @return cardinalità dell'array {@code values[]}
     */
    public int getNumberOfDistinctValues() {
        return values.length;
    }

    /**
     * Restituisce il valore discreto memorizzato nella posizione
     * {@code index} dell'array {@code values[]}.
     *
     * @param index posizione del valore da restituire
     * @return valore discreto in {@code values[index]}
     */
    public String getValue(int index) {
        return values[index];
    }

}
