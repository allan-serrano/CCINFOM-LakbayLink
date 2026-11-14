package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // store credentials in one central place
    private static final String URL = "jdbc:mysql://localhost:3306/G02_busbooking";
    private static String USER;
    private static String PASSWORD;

    public static void setUser(String user, String password) {
    	USER = user;
    	PASSWORD = password;
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}