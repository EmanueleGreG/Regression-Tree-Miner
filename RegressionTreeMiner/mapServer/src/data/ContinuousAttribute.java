package data;

/**
 * Classe concreta che modella un attributo a valori continui (numerici)
 * estendendo la superclasse {@link Attribute}. Viene utilizzata sia per
 * rappresentare l'attributo di classe (la variabile target da predire) sia
 * per gli attributi indipendenti numerici del training set.
 */
public final class ContinuousAttribute extends Attribute {

    private static final long serialVersionUID = 1L;

	/**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Attribute} per inizializzare nome e indice dell'attributo.
     *
     * @param name  nome simbolico dell'attributo
     * @param index identificativo numerico dell'attributo
     */
    ContinuousAttribute(String name, int index) {
        super(name, index);
    }

}
