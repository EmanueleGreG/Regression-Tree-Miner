/**
 * Package che contiene le classi del lato server dell'applicazione
 * client/server. Definisce le entità:
 * <ul>
 * <li>{@link server.MultiServer}: server in ascolto su una porta, che
 * accetta le connessioni dei client.</li>
 * <li>{@link server.ServerOneClient}: thread che gestisce il dialogo con
 * un singolo client secondo il protocollo dell'applicazione.</li>
 * <li>{@link server.UnknownValueException}: eccezione sollevata quando, in
 * fase di predizione, il client seleziona un ramo non valido.</li>
 * </ul>
 * Le richieste dei client vengono servite invocando le classi dei package
 * {@code data} e {@code tree}.
 */
package server;