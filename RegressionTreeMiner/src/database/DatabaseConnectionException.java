package database;

/**
 * Eccezione controllata (checked) sollevata quando l'accesso o la
 * connessione alla base di dati non va a buon fine, ad esempio per driver
 * mancante o connessione al DBMS fallita. Viene sollevata dalla classe
 * {@link DbAccess} e gestita dal codice chiamante.
 */
public class DatabaseConnectionException extends Exception {
    public DatabaseConnectionException() {
        super();
    }

    public DatabaseConnectionException(String message) {
        super(message);
    }

    public DatabaseConnectionException(String message, Throwable cause) {
        super(message, cause);
    }

    public DatabaseConnectionException(Throwable cause) {
        super(cause);
    }
}
