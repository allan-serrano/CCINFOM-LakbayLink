package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // store credentials in one central place
	// use machine's env variables to get host and port to establish connection
	private static final String HOST = System.getenv().getOrDefault("DB_HOST", "127.0.0.1");
	private static final String PORT = System.getenv().getOrDefault("DB_PORT", "3306");
	private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/G02_busbooking";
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