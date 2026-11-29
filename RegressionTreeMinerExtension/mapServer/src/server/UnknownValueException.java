package server;

/**
 * Eccezione controllata (checked) sollevata durante la fase di predizione
 * quando l'indice di ramo ricevuto dal client non seleziona un ramo valido
 * del nodo di split corrente. Viene sollevata dal metodo
 * {@link tree.RegressionTree#predictClass(java.io.ObjectInputStream, java.io.ObjectOutputStream)}
 * e gestita da {@link ServerOneClient}.
 */
public final class UnknownValueException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Costruttore di classe. Invoca il costruttore della superclasse
     * {@link Exception} passando il messaggio descrittivo dell'errore.
     *
     * @param message messaggio che descrive la causa dell'eccezione
     */
    public UnknownValueException(String message) {
        super(message);
    }
}