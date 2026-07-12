package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe che realizza l'accesso alla base di dati
 */
public class DbAccess {
    private final String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver";
    private final String DBMS = "jdbc:mysql";
    private final String SERVER = "localhost";
    private final String DATABASE = "MapDB";
    private final String PORT = "3306";
    private String USER = "MapUser";
    private String PASSWORD = "map";
    private Connection conn;

    /**
     * Costruttore di classe. Permette, tramite {@code Class.forName()}, di caricare 
     * i driver per il database a cui si vuole accedere. 
     * @throws DatabaseConnectionException per verificare che il caricamento dei driver
     * stia funzionando correttamente.
     */
    public DbAccess() throws DatabaseConnectionException {
        try {
            Class.forName(DRIVER_CLASS_NAME);
        } catch(ClassNotFoundException e) {
            throw new DatabaseConnectionException("[!] Driver not found: ", e);
        }
    }

    /**
     * Impartisce al class loader l’ordine di caricare il driver mysql, 
     * inizializza la connessione riferita da conn. 
     * @throws DatabaseConnectionException in caso 
     * di fallimento nella connessione al database. 
     */
    public void initConnection() throws DatabaseConnectionException {
        String connectionString = DBMS + "://" + SERVER + ":" + PORT + "/" + DATABASE + "?user=" + USER + "&password=" + PASSWORD + "&serverTimezone=UTC";
        System.out.println("Database connection String: " + connectionString);

        try {
            conn = DriverManager.getConnection(connectionString);
            System.out.println("Database connection established");

        } catch(SQLException e) {
			throw new DatabaseConnectionException("[!] Database connection failed", e);

        }
    }

    /**
     * Restituisce l'oggetto {@link Connection} {@code conn}
     * @return connessione
     */
    public Connection getConnection() {
        return conn;
    }

    /**
     * Chiude la connessione al database.
     * @throws SQLException nel caso di errori durante la chiusura della connessione.
     */
    public void closeConnection() throws SQLException {
        conn.close();
    }

    public static void main(String args[]) {
        try {
            DbAccess db = new DbAccess();
            db.initConnection();
            db.closeConnection();

        } catch (DatabaseConnectionException e) {
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("[!] SQLException: " + e.getMessage());
            System.out.println("[!] SQLState: " + e.getSQLState());
            System.out.println("[!] VendorError: " + e.getErrorCode());
        }
    }
}
