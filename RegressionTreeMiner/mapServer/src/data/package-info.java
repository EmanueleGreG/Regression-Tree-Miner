/**
 * Package che contiene le classi per la rappresentazione del training set
 * su cui viene appreso l'albero di regressione. Definisce le entità:
 * <ul>
 * <li>{@link data.Data}: training set completo, caricato da una tabella
 * della base di dati.</li>
 * <li>{@link data.Attribute}: astrazione di un attributo, con le
 * specializzazioni {@link data.ContinuousAttribute} (valori numerici) e
 * {@link data.DiscreteAttribute} (insieme finito di valori).</li>
 * <li>{@link data.TrainingDataException}: eccezione sollevata quando
 * l'acquisizione del training set non va a buon fine.</li>
 * </ul>
 * Le classi si appoggiano al package {@code database} per la lettura dei
 * dati e forniscono al package {@code tree} gli esempi e gli attributi
 * usati in fase di apprendimento.
 */
package data;