package database;

/**
 * Eccezione controllata (checked) sollevata quando un'interrogazione alla
 * base di dati restituisce un result set vuoto, ovvero quando la tabella
 * interrogata non contiene alcuna tupla. Viene sollevata dalla classe
 * {@link TableData} e gestita dal codice chiamante.
 */
public final class EmptySetException extends Exception {

    private static final long serialVersionUID = 1L;

	/**
     * Costruttore di default. Invoca il costruttore della superclasse
     * {@link Exception} senza messaggio.
     */
    protected EmptySetException() {
        super();
    }

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando il messaggio descrittivo dell'errore.
     *
     * @param message messaggio che descrive la causa dell'eccezione
     */
    protected EmptySetException(String message) {
        super(message);
    }
}
