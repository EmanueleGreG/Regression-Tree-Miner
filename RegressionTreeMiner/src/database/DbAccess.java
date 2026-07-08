package database;

import java.sql.Connection;

public class DbAccess {
    private final String DRIVER_CLASS_NAME = "com.mysql.cj.jbcd.Driver";
    private final String DBMS = "jbdc:mysql";
    private final String DATABASE = "MapDB";
    private final String PORT = "3306";
    private String USER = "MapUser";
    private String PASSWORD = "map";
    private Connection conn;

    public DbAccess() throws DatabaseConnectionException {
        try {
            Class.forName(DRIVER_CLASS_NAME).newInstance();
        } catch(ClassNotFoundException e) {
      //    System.out.println("[!] Driver not found: " + e.getMessage());
            throw new DatabaseConnectionException("[!] Driver not found: " + e.getMessage());
        } catch(InstantiationException e) {
      //    System.out.println("[!] Error during instantiation: " + e.getMessage());
            throw new DatabaseConnectionException("[!] Error during instantiation: " + e.getMessage());
        } catch(IllegalAccessException e) {
      //    System.out.println("[!] Cannot access the driver: " + e.getMessage());
            throw new DatabaseConnectionException("[!] Cannot access the driver: " + e.getMessage());
        }

    }
}
