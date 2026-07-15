package server;

import tree.RegressionTree;

/**
 * Eccezione controllata (checked) sollevata durante la fase di predizione
 * quando il valore acquisito da tastiera per un attributo di un nuovo
 * esempio da classificare è mancante o fuori range, ovvero non consente
 * di selezionare un ramo valido del nodo di split corrente. Viene
 * sollevata dal metodo {@link RegressionTree#predictClass()} e gestita
 * dal metodo chiamante.
 */
public final class UnknownValueException extends RuntimeException {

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