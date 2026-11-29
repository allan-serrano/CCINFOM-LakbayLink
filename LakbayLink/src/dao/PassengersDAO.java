package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.math.BigDecimal;

import database.DBConnection;
import models.Passengers;
import models.Bookings;

public class PassengersDAO {
	private static Connection connection = null;
	
	public static void setConnection() throws SQLException{
		connection = DBConnection.getConnection();
	}
	
	public static int getCount() throws SQLException{
		PreparedStatement statement = connection.prepareStatement(
                "SELECT count(DISTINCT passno) AS total FROM passengers");
		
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
	
	public static void deletion(String id) throws SQLException{
		PreparedStatement statement;
		statement = connection.prepareStatement(
                "SELECT count(b.bookno) AS booking_count FROM passengers p JOIN bookings b" +
				" ON p.passno = b.passno WHERE p.passno = ?");
		statement.setString(1, id);
		
		ResultSet result = statement.executeQuery();
		int totalBookings = 0;
		
		while (result.next()) {
			totalBookings = result.getInt("booking_count");
		}
		
		if (totalBookings > 0) 
			{
				statement.close();
				throw new SQLException("[!] Passenger has bookings, record cannot be deleted.");
			}
		
		statement = connection.prepareStatement("DELETE FROM passengers WHERE passno = ?");
		statement.setString(1, id);
		
		statement.executeUpdate();
	}
	
	public static ArrayList<Bookings> retrieveBookings(String id) throws SQLException{
		PreparedStatement statement;
		statement = connection.prepareStatement(
                "SELECT b.* FROM passengers p LEFT JOIN bookings b" +
				" ON p.passno = b.passno WHERE p.passno = ? ORDER BY b.bookedat DESC");
		statement.setString(1, id);
		
		ResultSet results = statement.executeQuery();
		
		ArrayList<Bookings> bookings = new ArrayList<>();
		
		while(results.next()) {
			String bookno = results.getString("bookno");
			String passno = results.getString("passno");
			String tripno = results.getString("tripno");
			int seatno = results.getInt("seatno");
			LocalDateTime bookedat = results.getObject("bookedat", LocalDateTime.class);
			String bookstat = results.getString("bookstat");
			BigDecimal quotfare = results.getObject("quotfare", BigDecimal.class);
			LocalDateTime paidat = results.getObject("paidat", LocalDateTime.class);
			String paymeth = results.getString("paymeth");
			String payref = results.getString("payref");
			int bookversion = results.getInt("bookversion");
			
			bookings.add(new Bookings(
					bookno, passno, tripno, seatno, bookedat, bookstat, quotfare, paidat, paymeth, payref, bookversion));
		}
		
		return bookings;
	}
	
	public static ArrayList<Passengers> getMatches(String input, int choice) throws SQLException {
		PreparedStatement statement;
		
		switch (choice) {
		    case 1:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone, email FROM passengers WHERE passno = ?");
		        statement.setString(1, "%" + input + "%");
		        break;
		    case 2:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone, email FROM passengers WHERE fullname LIKE ?");
		        statement.setString(1, "%" + input + "%");
		        break;
		    default:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone, email FROM passengers WHERE phone LIKE ?");
		        statement.setString(1, "%" + input + "%");
		        break;
		}
		
		ResultSet results = statement.executeQuery();
		
		// convert data to objects
		// we do this to prevent data leakage from not closing statements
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
