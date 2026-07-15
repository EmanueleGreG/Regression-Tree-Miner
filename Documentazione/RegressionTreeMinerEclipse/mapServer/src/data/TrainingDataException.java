package data;

/**
 * Eccezione controllata (checked) sollevata in fase di acquisizione del
 * training set quando la lettura dei dati non va a buon fine. In
 * particolare modella i casi di file inesistente, schema mancante,
 * training set vuoto oppure training set privo di variabile target
 * numerica. Viene sollevata dal costruttore della classe {@link Data} e
 * gestita dal codice chiamante (ad esempio la classe {@code MainTest}).
 */
public final class TrainingDataException extends Exception {

    private static final long serialVersionUID = 1L;

	/**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando il messaggio descrittivo dell'errore.
     *
     * @param message messaggio che descrive la causa dell'eccezione
     */
    protected TrainingDataException(String message) {
        super(message);
    }

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando la causa dell'eccezione.
     *
     * @param cause eccezione originaria che ha provocato questa eccezione
     */
    protected TrainingDataException(Throwable cause) {
        super(cause);
    }
}
