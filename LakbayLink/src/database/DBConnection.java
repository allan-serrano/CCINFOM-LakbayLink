package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // store credentials in one central place
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/G02_busbooking";
    private static String USER;
    private static String PASSWORD;
    private static Connection connection = null;

    public static void setUser(String user, String password) throws SQLException {
    	USER = user;
    	PASSWORD = password;
    	connection = DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    public static Connection getConnection() {
        return connection;
    }
    
    public static void closeConnection() throws SQLException{
    	connection.close();
    }
}