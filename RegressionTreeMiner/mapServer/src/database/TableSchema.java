package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * Classe che modella lo schema di una tabella della base di dati
 * relazionale, ovvero l'elenco ordinato delle sue colonne. Lo schema viene
 * ricostruito interrogando i metadati del database ({@link DatabaseMetaData})
 * tramite la connessione fornita da un oggetto {@link DbAccess}: per ciascuna
 * colonna riconosciuta viene istanziato un oggetto {@link Column}, il cui
 * tipo SQL è normalizzato in un tipo logico ({@code "string"} o
 * {@code "number"}). La classe implementa {@code Iterable<Column>} così da
 * consentire l'iterazione diretta sulle colonne che compongono lo schema.
 */
public final class TableSchema implements Iterable<Column> {

    /** Lista ordinata delle colonne che compongono lo schema della tabella. */
    private List<Column> tableSchema = new ArrayList<Column>();

    /**
     * Costruttore di classe. Ricava dai metadati della base di dati lo schema
     * della tabella indicata da {@code tableName}: per ogni colonna il cui
     * tipo SQL è presente nella tabella di corrispondenza tipi SQL/logici,
     * istanzia un oggetto {@link Column} (avvalorato con nome e tipo logico
     * normalizzato) e lo aggiunge alla lista {@code tableSchema}. Le colonne
     * il cui tipo SQL non è mappato vengono ignorate.
     *
     * @param db        oggetto {@link DbAccess} che gestisce la connessione
     *                  alla base di dati
     * @param tableName nome della tabella di cui ricavare lo schema
     * @throws SQLException se si verifica un errore nell'accesso ai metadati
     *                      della base di dati
     */
    public TableSchema(DbAccess db, String tableName) throws SQLException {

        HashMap<String, String> mapSQL_JAVATypes = new HashMap<String, String>();

        mapSQL_JAVATypes.put("CHAR", "string");
        mapSQL_JAVATypes.put("VARCHAR", "string");
        mapSQL_JAVATypes.put("LONGVARCHAR", "string");
        mapSQL_JAVATypes.put("BIT", "string");
        mapSQL_JAVATypes.put("SHORT", "number");
        mapSQL_JAVATypes.put("INT", "number");
        mapSQL_JAVATypes.put("LONG", "number");
        mapSQL_JAVATypes.put("FLOAT", "number");
        mapSQL_JAVATypes.put("DOUBLE", "number");

        Connection con = db.getConnection();
        DatabaseMetaData meta = con.getMetaData();
        ResultSet res = meta.getColumns(null, null, tableName, null);

        while (res.next()) {

            if (mapSQL_JAVATypes.containsKey(res.getString("TYPE_NAME")))
                tableSchema.add(new Column(
                        res.getString("COLUMN_NAME"),
                        mapSQL_JAVATypes.get(res.getString("TYPE_NAME"))));

        }
        res.close();

    }

    /**
     * Restituisce il numero di colonne (attributi) presenti nello schema
     * della tabella.
     *
     * @return cardinalità della lista {@code tableSchema}
     */
    public int getNumberOfAttributes() {
        return tableSchema.size();
    }

    /**
     * Restituisce l'oggetto {@link Column} in posizione {@code index}
     * nello schema della tabella.
     *
     * @param index posizione della colonna nello schema
     * @return colonna corrispondente all'indice specificato
     */
    public Column getColumn(int index) {
        return tableSchema.get(index);
    }

    /**
     * Itera la lista {@code tableSchema} restituendo le colonne memorizzate
     * in essa.
     *
     * @return iteratore sulle colonne dello schema
     */
    @Override
    public Iterator<Column> iterator() {
        return tableSchema.iterator();
    }

}