package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.ArrayList;

import database.DBConnection;
import models.Passengers;

public class PassengersDAO {
	private static Connection connection = null;
	
	public static void setConnection() throws SQLException{
		if (connection == null || connection.isClosed()) {
	        connection = DBConnection.getConnection();
	    }
	}
	
	public static int getCount() throws SQLException{
		PreparedStatement statement = connection.prepareStatement(
                "SELECT count(*) AS total FROM passengers;");
		
		int total = 0;

		try (ResultSet result = statement.executeQuery()) {
		    if (result.next()) {
		        total = result.getInt("total");
		    }
		}
		
		if(total > 0) total++;
		statement.close();
		
		return total;
	}
	
	public static String generateID() throws SQLException {
		int numerical = getCount();
		
		return "PAX" + String.format("%05d", numerical);
	}
	
	public static int insert(String name, String id, String phone, String email) throws SQLException{
		PreparedStatement statement = null;
		
		if(email != null) {
			statement = connection.prepareStatement(
				"INSERT INTO passengers (passno, fullname, phone, email) VALUES (?, ?, ?, ?)");
			statement.setString(1, id);
			statement.setString(2, name);
			statement.setString(3, phone);
			statement.setString(4, email);
		}
		else {
			statement = connection.prepareStatement(
					"INSERT INTO passengers (passno, fullname, phone) VALUES (?, ?, ?)");
				statement.setString(1, id);
				statement.setString(2, name);
				statement.setString(3, phone);
		}
		int res = statement.executeUpdate();
		statement.close();
		
		return res;
	}
	
	public static void updatePassenger(String input, String passno,  int choice) throws SQLException {
		PreparedStatement statement = null;
		
		switch(choice) {
			case 1: 
				statement = connection.prepareStatement(
		                "UPDATE passengers SET fullname = ? WHERE passno = ?;");
				break;
			case 2:
				
				statement = connection.prepareStatement(
		                "UPDATE passengers SET phone = ? WHERE passno = ?;");
				break;
			case 3:
				statement = connection.prepareStatement(
		                "UPDATE passengers SET email = ? WHERE passno = ?;");
				break;
		}
		
		statement.setString(1, input);
		statement.setString(2, passno);
		
		statement.executeUpdate();
		statement.close();
	}
	
<<<<<<< HEAD
	public static void deletion(String id) throws SQLException{
		PreparedStatement statement;
		statement = connection.prepareStatement(
                "SELECT		count(b.bookno) AS booking_count "
               +"FROM 		passengers p JOIN bookings b "
			   +"						ON p.passno = b.passno WHERE p.passno = ?");
		statement.setString(1, id);
		
		ResultSet result = statement.executeQuery();
		int totalBookings = 0;
		
		while (result.next()) {
			totalBookings = result.getInt("booking_count");
		}
		
		if (totalBookings > 0) 
			{
				statement.close();
				throw new SQLException("[!] Cannot delete: this passenger has existing bookings.");
			}
		
		statement = connection.prepareStatement("DELETE FROM passengers WHERE passno = ?");
		statement.setString(1, id);
		
		statement.executeUpdate();
		statement.close();
	}
	
	public static ArrayList<Passengers> retrieveReport1(LocalDate start, LocalDate end, int minimum) throws SQLException {
		if(connection == null) setConnection();
		PreparedStatement statement;
		statement = connection.prepareStatement(
		        "SELECT   p.passno, p.fullname, COUNT(t.tripno) AS book_count, p.phone, p.email "
		      + "FROM     passengers p LEFT JOIN bookings b "
		      +                 			"ON p.passno = b.passno "
		      +                 			"AND b.bookstat IN ('Reserved', 'Paid') "
		      +         			  "LEFT JOIN trips t "
		      +                 			"ON b.tripno = t.tripno "
		      +                 			"AND DATE(t.departs) >= ? "
		      +                 			"AND DATE(t.departs) <= ? "
		      + "GROUP BY p.passno "
		      + "ORDER BY book_count DESC, p.passno DESC");
		
		statement.setObject(1, start);
		statement.setObject(2, end);
		
		ResultSet results = statement.executeQuery();
		
		ArrayList<Passengers> passengers = new ArrayList<>();
		while(results.next()) {
			String passno = results.getString("passno");
			String fullname = results.getString("fullname");
			int bookingcount = results.getInt("book_count");
			String phone = results.getString("phone");
			String email = results.getString("Email");
			
			if (bookingcount >= minimum) passengers.add(new Passengers(passno, fullname, bookingcount, phone, email));
		}
		
		statement.close();
		return passengers;
	}
	
	public static Passengers getPassenger(String id) throws SQLException, NullPointerException {
		PreparedStatement statement = connection.prepareStatement(
				"SELECT 	* "
				+ "FROM		passengers "
				+ "WHERE	passno = ? ");
		statement.setString(1, id);
		
		ResultSet result = statement.executeQuery();
		
		if (result.next()) {
	        String name = result.getString("fullname");
	        String phone = result.getString("phone");
	        String email = result.getString("email");
	        
	        statement.close();
	        return new Passengers(id, name, phone, email);
	    }
		else { 
			statement.close();
			throw new NullPointerException("[!] No matching passenger with the inputted passenger number.");
		}
	}
	
	public static ArrayList<Passengers> getAllPassengers() throws SQLException, NullPointerException{
		PreparedStatement statement = connection.prepareStatement(
				"SELECT 	* "
				+ "FROM		passengers "
				+ "ORDER BY 	fullname, passno");
		
		ResultSet results = statement.executeQuery();
		
		// convert data to objects
		ArrayList<Passengers> passengers = new ArrayList<Passengers>();
		while (results.next()) {
			String id = results.getString("passno");
			String name = results.getString("fullname");
			String phone = results.getString("phone");
			String email = results.getString("email");
					
			passengers.add(new Passengers(id, name, phone, email));
		}
				
		statement.close();
		return passengers;
	}
	
=======
>>>>>>> Arc3
	public static ArrayList<Passengers> getMatches(String input, int choice) throws SQLException {
		PreparedStatement statement;
		
		switch (choice) {
		    case 1:
		        statement = connection.prepareStatement(
<<<<<<< HEAD
		                "SELECT 	passno, fullname, phone, email "
		        	   +"FROM 		passengers "
		        	   +"WHERE 		passno LIKE ? "
		        	   +"ORDER BY 	fullname, passno");
		        statement.setString(1, "%" + input + "%");
=======
		                "SELECT passno, fullname, phone, email FROM passengers WHERE passno = ?");
		        statement.setInt(1, Integer.parseInt(input.trim()));
>>>>>>> Arc3
		        break;
		    case 2:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone, email FROM passengers WHERE fullname LIKE ?");
		        statement.setString(1, "%" + input + "%");
		        break;
		    default:
		        statement = connection.prepareStatement(
<<<<<<< HEAD
		                "SELECT 	passno, fullname, phone, email "
		               +"FROM 		passengers "
		               +"WHERE 		phone LIKE ? "
		               +"ORDER BY 	fullname, passno");
=======
		                "SELECT passno, fullname, phone, email FROM passengers WHERE phone LIKE ?");
>>>>>>> Arc3
		        statement.setString(1, "%" + input + "%");
		        break;
		}
		
		ResultSet results = statement.executeQuery();
		
		// convert data to objects
		ArrayList<Passengers> passengers = new ArrayList<Passengers>();
		while (results.next()) {
			String id = results.getString("passno");
			String name = results.getString("fullname");
			String phone = results.getString("phone");
			String email = results.getString("email");
			
			passengers.add(new Passengers(id, name, phone, email));
		}
		
		statement.close();
		return passengers;
	}
}
