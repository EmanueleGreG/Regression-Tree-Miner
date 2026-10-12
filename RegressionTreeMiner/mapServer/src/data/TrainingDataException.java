package data;

/**
 * Eccezione controllata (checked) sollevata in fase di acquisizione del
 * training set dalla base di dati quando la lettura non va a buon fine. In
 * particolare modella i casi di connessione al database fallita, tabella
 * inesistente, tabella con meno di due colonne, tabella priva di tuple e
 * ultima colonna (attributo target) non numerica. Viene sollevata dal
 * costruttore della classe {@link Data} e gestita dal codice chiamante
 * (la classe {@code server.ServerOneClient}).
 */
public final class TrainingDataException extends Exception {

    private static final long serialVersionUID = 1L;

	/**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando il messaggio descrittivo dell'errore.
     *
     * @param message messaggio che descrive la causa dell'eccezione
     */
    TrainingDataException(String message) {
        super(message);
    }

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando la causa dell'eccezione, che viene così
     * avvolta (wrap): il messaggio coincide con {@code cause.toString()}.
     *
     * @param cause eccezione originaria che ha provocato questa eccezione
     */
    TrainingDataException(Throwable cause) {
        super(cause);
    }
}
