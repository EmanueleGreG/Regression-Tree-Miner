package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe che realizza l'accesso alla base di dati
 */
public final class DbAccess {

    /** Nome completo della classe driver JDBC per MySQL. */
    private final String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver";

    /** Identificativo del DBMS nella stringa di connessione. */
    private final String DBMS = "jdbc:mysql";

    /** Indirizzo del server su cui è in esecuzione il DBMS. */
    private final String SERVER = "localhost";

    /** Nome della base di dati a cui connettersi. */
    private final String DATABASE = "MapDB";

    /** Porta su cui il DBMS è in ascolto. */
    private final String PORT = "3306";

    /** Nome utente per l'accesso alla base di dati. */
    private final String USER_ID = "MapUser";

    /** Password per l'accesso alla base di dati. */
    private final String PASSWORD = "map";

    /** Connessione attiva verso la base di dati. */
    private Connection conn;

    /**
     * Impartisce al class loader l'ordine di caricare il driver mysql,
     * inizializza la connessione riferita da {@code conn}.
     *
     * @throws DatabaseConnectionException in caso di driver non trovato o di
     *                                     fallimento nella connessione al
     *                                     database
     */
    public void initConnection() throws DatabaseConnectionException {
        try {
            Class.forName(DRIVER_CLASS_NAME);
        } catch (ClassNotFoundException e) {
            throw new DatabaseConnectionException("Driver not found.");
        }

        String connectionString = DBMS + "://" + SERVER + ":" + PORT + "/" + DATABASE + "?user=" + USER_ID
                + "&password="
                + PASSWORD + "&serverTimezone=UTC";

        try {
            conn = DriverManager.getConnection(connectionString);
            System.out.println("Database connection established");

        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database connection failed.");

        }
    }

    /**
     * Restituisce l'oggetto {@link Connection} {@code conn}
     * 
     * @return connessione
     */
    Connection getConnection() {
        return conn;
    }

       /**
     * Chiude la connessione {@code conn} alla base di dati, se è stata
     * inizializzata. Se la connessione non è mai stata stabilita (ad esempio
     * perché {@link #initConnection()} è fallito) il metodo non effettua
     * alcuna operazione. Un eventuale errore in fase di chiusura viene
     * gestito internamente e segnalato su standard error, senza essere
     * propagato al chiamante.
     */
    public void closeConnection() {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Database connection closing failed!");
            }
        }
    }
}
