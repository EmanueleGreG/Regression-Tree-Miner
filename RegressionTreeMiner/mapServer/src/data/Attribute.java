package data;

import java.io.Serializable;

/**
 * Classe astratta che modella l'astrazione di un generico attributo del
 * training set. Un attributo è caratterizzato da un nome simbolico e da un
 * identificativo numerico che ne indica la posizione nello schema dei dati.
 * Le sottoclassi {@link DiscreteAttribute} e {@link ContinuousAttribute}
 * specializzano questa astrazione rispettivamente per attributi a valori
 * discreti e continui.
 */
public abstract class Attribute implements Serializable {

	private static final long serialVersionUID = 1L;

	/** Nome simbolico dell'attributo. */
    private String name;

    /** Identificativo numerico dell'attributo (posizione nello schema). */
    private int index;

    /**
     * Costruttore di classe. Inizializza i valori dei membri {@code name}
     * e {@code index}.
     *
     * @param name  nome simbolico dell'attributo
     * @param index identificativo numerico dell'attributo
     */
    protected Attribute(String name, int index) {
        this.name = name;
        this.index = index;
    }

    /**
     * Restituisce il nome simbolico dell'attributo.
     *
     * @return valore del membro {@code name}
     */
    public String getName() {
        return name;
    }

    /**
     * Restituisce l'identificativo numerico dell'attributo.
     *
     * @return valore del membro {@code index}
     */
    public int getIndex() {
        return index;
    }

}
