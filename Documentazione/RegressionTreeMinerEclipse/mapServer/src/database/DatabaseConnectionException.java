package database;

/**
 * Eccezione controllata (checked) sollevata quando l'accesso o la
 * connessione alla base di dati non va a buon fine, ad esempio per driver
 * mancante o connessione al DBMS fallita. Viene sollevata dalla classe
 * {@link DbAccess} e gestita dal codice chiamante.
 */
public final class DatabaseConnectionException extends Exception {
    private static final long serialVersionUID = 1L;

	/**
     * Costruttore di default. Invoca il costruttore della superclasse
     * {@link Exception} senza messaggio.
     */
    protected DatabaseConnectionException() {
        super();
    }

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando il messaggio descrittivo dell'errore.
     *
     * @param message messaggio che descrive la causa dell'eccezione
     */
    protected DatabaseConnectionException(String message) {
        super(message);
    }

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando messaggio e causa dell'errore.
     *
     * @param message messaggio che descrive la causa dell'eccezione
     * @param cause   eccezione originaria che ha provocato questa eccezione
     */
    protected DatabaseConnectionException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando la causa dell'errore.
     *
     * @param cause eccezione originaria che ha provocato questa eccezione
     */
    protected DatabaseConnectionException(Throwable cause) {
        super(cause);
    }
}
