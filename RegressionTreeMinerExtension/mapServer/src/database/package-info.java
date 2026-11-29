/**
 * Package che contiene le classi per l'accesso alla base di dati MySQL
 * tramite JDBC. Definisce le entità:
 * <ul>
 * <li>{@link database.DbAccess}: gestione della connessione alla base di
 * dati.</li>
 * <li>{@link database.TableSchema} e {@link database.Column}: schema di una
 * tabella e singola colonna, con tipo normalizzato in stringa o numero.</li>
 * <li>{@link database.TableData}: interrogazioni per estrarre le tuple e i
 * valori distinti di una colonna.</li>
 * <li>{@link database.Example}: singola tupla letta dalla tabella.</li>
 * <li>{@link database.DatabaseConnectionException} e
 * {@link database.EmptySetException}: eccezioni per connessione fallita e
 * result set vuoto.</li>
 * </ul>
 * Le classi sono utilizzate dal package {@code data} per costruire il
 * training set.
 */
package database;