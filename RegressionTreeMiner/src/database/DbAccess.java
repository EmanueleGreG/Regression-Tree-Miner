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

    
}
