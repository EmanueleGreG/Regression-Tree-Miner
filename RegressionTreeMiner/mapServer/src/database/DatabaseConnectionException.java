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
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando il messaggio descrittivo dell'errore.
     *
     * @param message messaggio che descrive la causa dell'eccezione
     */
    DatabaseConnectionException(String message) {
        super(message);
    }

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando la causa dell'eccezione, che viene così
     * avvolta (wrap): il messaggio coincide con {@code cause.toString()}.
     *
     * @param cause eccezione originaria che ha provocato questa eccezione
     */
    DatabaseConnectionException(Throwable cause) {
        super(cause);
    }
}
