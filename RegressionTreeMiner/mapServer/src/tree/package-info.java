/**
 * Package che contiene le classi per l'apprendimento e l'uso dell'albero
 * di regressione. Definisce le entità:
 * <ul>
 * <li>{@link tree.RegressionTree}: albero di regressione, con i metodi di
 * apprendimento, stampa, predizione e serializzazione su file.</li>
 * <li>{@link tree.Node}: astrazione di un nodo, con le specializzazioni
 * {@link tree.LeafNode} (foglia con valore predetto) e
 * {@link tree.SplitNode} (nodo di test su un attributo).</li>
 * <li>{@link tree.DiscreteNode} e {@link tree.ContinuousNode}: nodi di
 * split per attributi discreti e continui.</li>
 * </ul>
 * L'albero viene appreso a partire da un training set del package
 * {@code data} e interrogato dal package {@code server} in fase di
 * predizione.
 */
package tree;