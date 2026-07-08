package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbAccess {
    private final String DRIVER_CLASS_NAME = "com.mysql.cj.jbcd.Driver";
    private final String DBMS = "jbdc:mysql";
    private final String SERVER = "localhost";
    private final String DATABASE = "MapDB";
    private final String PORT = "3306";
    private String USER = "MapUser";
    private String PASSWORD = "map";
    private Connection conn;

    public DbAccess() throws DatabaseConnectionException {
        try {
            Class.forName(DRIVER_CLASS_NAME).newInstance();
        } catch(ClassNotFoundException e) {
            System.out.println("[!] Driver not found: " + e.getMessage());
            throw new DatabaseConnectionException();
        } catch(InstantiationException e) {
            System.out.println("[!] Error during instantiation: " + e.getMessage());
            throw new DatabaseConnectionException();
        } catch(IllegalAccessException e) {
            System.out.println("[!] Cannot access the driver: " + e.getMessage());
            throw new DatabaseConnectionException();
        }
    }

    public void initConnection() throws DatabaseConnectionException {
        String connectionString = DBMS + "://" + SERVER + ":" + PORT + "/" + DATABASE + "?user=" + USER + "&password=" + PASSWORD + "&serverTimezone=UTC";
        System.out.println("Connection String: " + connectionString);

        try {
            conn = DriverManager.getConnection(connectionString);

        } catch(SQLException e) {

            System.out.println("[!] SQLException: " + e.getMessage());
			System.out.println("[!] SQLState: " + e.getSQLState());
			System.out.println("[!] VendorError: " + e.getErrorCode());
			throw new DatabaseConnectionException();
        }
    }

    public Connection getConnection() {
        return conn;
    }

    public void closeConnection() throws SQLException {
        try {
            conn.close();
        } catch(SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void main(String args[]) {
        try {
            DbAccess db = new DbAccess();
            db.initConnection();
            db.closeConnection();

        } catch (DatabaseConnectionException e) {
            System.out.println(e.getMessage());

        } catch (SQLException e) {
            System.out.println("[!] SQLException: " + e.getMessage());
            System.out.println("[!] SQLState: " + e.getSQLState());
            System.out.println("[!] VendorError: " + e.getErrorCode());
        }
    }
}
