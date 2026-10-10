package database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Classe che modella l'insieme delle transazioni collezionate in una tabella
 * della base di dati relazionale. La singola transazione è modellata dalla
 * classe {@link Example}. La classe si occupa di formulare ed eseguire le
 * interrogazioni SQL necessarie a estrarre gli esempi di addestramento e i
 * valori assunti dalle singole colonne, appoggiandosi alla connessione
 * fornita da un oggetto {@link DbAccess} e allo schema ricavato da
 * {@link TableSchema}.
 */
public final class TableData {

    /** Oggetto che gestisce l'accesso e la connessione alla base di dati. */
    private DbAccess db;

    /**
     * Tipo enumerato che modella le funzioni di aggregazione SQL ammesse
     * nelle interrogazioni di aggregazione. Restringendo a livello di tipo i
     * valori ammissibili alle sole costanti {@code MIN} e {@code MAX}, si
     * demanda al compilatore la verifica di correttezza del parametro,
     * evitando gli errori a tempo di esecuzione che deriverebbero dall'uso
     * di una semplice stringa.
     */
    enum QUERY_TYPE {
        MIN, MAX
    }

    /**
     * Costruttore di classe. Inizializza il valore del membro {@code db}.
     *
     * @param db oggetto {@link DbAccess} che gestisce la connessione alla
     *           base di dati
     */
    public TableData(DbAccess db) {
        this.db = db;
    }

    /**
     * Ricava lo schema della tabella con nome {@code table} ed esegue una
     * interrogazione per estrarne tutte le tuple. Per ogni tupla del result
     * set si estraggono i valori dei singoli campi, interpretandoli come
     * numerici o testuali in base al tipo della colonna corrispondente, e li
     * si aggiungono all'oggetto {@link Example} che si sta costruendo. Gli
     * esempi così ottenuti sono raccolti nella lista restituita.
     *
     * @param table nome della tabella nella base di dati
     * @return lista delle transazioni memorizzate nella tabella
     * @throws SQLException      in presenza di errori nell'esecuzione della
     *                           query o qualora lo schema della tabella
     *                           risulti privo di colonne
     * @throws EmptySetException se il result set restituito
     *                           dall'interrogazione è vuoto
     */
    public List<Example> getTransazioni(String table) throws SQLException, EmptySetException {
        LinkedList<Example> transSet = new LinkedList<Example>();
        Statement statement;
        TableSchema tSchema = new TableSchema(db, table);

        String query = "select ";

        for (int i = 0; i < tSchema.getNumberOfAttributes(); i++) {
            Column c = tSchema.getColumn(i);
            if (i > 0)
                query += ",";
            query += c.getColumnName();
        }
        if (tSchema.getNumberOfAttributes() == 0)
            throw new SQLException("Table " + table + " does not exist or has no supported columns");
        query += (" FROM " + table);

        statement = db.getConnection().createStatement();
        ResultSet rs = statement.executeQuery(query);
        boolean empty = true;
        while (rs.next()) {
            empty = false;
            Example currentTuple = new Example();
            for (int i = 0; i < tSchema.getNumberOfAttributes(); i++)
                if (tSchema.getColumn(i).isNumber())
                    currentTuple.add(rs.getDouble(i + 1));
                else
                    currentTuple.add(rs.getString(i + 1));
            transSet.add(currentTuple);
        }
        rs.close();
        statement.close();
        if (empty)
            throw new EmptySetException("Table " + table + " has no tuples");

        return transSet;

    }

    /**
     * Formula ed esegue una interrogazione SQL per estrarre i valori distinti
     * assunti dalla colonna {@code column} nella tabella {@code table},
     * ordinati in modalità ascendente. Poiché l'interrogazione seleziona una
     * sola colonna, il valore di ciascuna tupla del result set è letto in
     * posizione 1, interpretandolo come numerico o testuale in base al tipo
     * della colonna. I valori sono raccolti in un {@code TreeSet}, che
     * garantisce sia l'assenza di duplicati sia l'ordinamento naturale degli
     * elementi.
     *
     * @param table  nome della tabella nella base di dati
     * @param column colonna di cui estrarre i valori distinti
     * @return insieme dei valori distinti assunti dalla colonna, ordinati in
     *         modalità ascendente
     * @throws SQLException in presenza di errori nell'esecuzione della query
     */
    public Set<Object> getDistinctColumnValues(String table, Column column) throws SQLException {
        Set<Object> valueSet = new TreeSet<Object>();
        Statement statement;

        String query = "SELECT DISTINCT " + column.getColumnName() + " FROM " + table + " ORDER BY "
                + column.getColumnName()
                + " ASC";

        statement = db.getConnection().createStatement();
        ResultSet rs = statement.executeQuery(query);

        while (rs.next()) {
            if (column.isNumber()) {
                valueSet.add(rs.getDouble(1));
            } else {
                valueSet.add(rs.getString(1));
            }
        }
        rs.close();
        statement.close();

        return valueSet;
    }

}