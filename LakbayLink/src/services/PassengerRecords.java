package services;
import models.Passengers;
import database.DBConnection;
import java.util.*;
import java.sql.*;

public class PassengerRecords {
	private static Scanner scan = new Scanner(System.in);
	private static Connection connection = null;
	
	public static ArrayList<Passengers> getMatches(String input, int choice) throws SQLException {
		PreparedStatement statement;
		
		switch (choice) {
		    case 1:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone FROM passengers WHERE passno = ?");
		        statement.setInt(1, Integer.parseInt(input.trim()));
		        break;
		    case 2:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone FROM passengers WHERE fullname LIKE ?");
		        statement.setString(1, "%" + input + "%");
		        break;
		    default:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone FROM passengers WHERE phone LIKE ?");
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
			
			passengers.add(new Passengers(id, name, phone));
		}
		
		return passengers;
	}
	
	public static void registration() {
		try {
			connection = DBConnection.getConnection();
			
			System.out.println("\n========REGISTRATION========");
			
			// get name
			System.out.print("\nFull Name (First Name, Last Name): ");
			String name = scan.nextLine();
			
			// get number
			System.out.print("Phone Number: ");
			String phone = scan.nextLine();
			
			// get email
			System.out.println("Do you want to add an Email?[Y/N]");
			String hasEmail;
			String email = null;
			
			while(true) {
				try {
					hasEmail = scan.nextLine();
					
					switch(hasEmail.trim().toUpperCase()) {
						case "Y": 
							System.out.print("Email: ");
							email = scan.nextLine();
							break;
						case "N":
							break;
						default:
							throw new IllegalArgumentException("Invalid input! Please try again.");
					}
					
					break;
				} catch(IllegalArgumentException e) {
					System.out.println(e.getMessage());
				}
			}
			
			
			// get total passengers
			PreparedStatement statement = connection.prepareStatement(
	                "SELECT count(*) AS total FROM passengers;");
			
			int total = 0;

			try (ResultSet result = statement.executeQuery()) {
			    if (result.next()) {
			        total = result.getInt("total");
			    }
			}
			
			if(total > 0) total++;
			
			int zeroes = 5;
			
			// get the digits of total
			int total_digits = 0;
			int temp = total;
			while(temp > 0) {
				temp /= 10;
				total_digits++;
				
			}
			
			zeroes -= total_digits;
			
			// example id: PAX00073
			String id = "PAX";
			
			// append zeroes if any
			while(zeroes > 0) {
				id += "0";
				zeroes--;
			}
			
			// append unique number
			id += total;
			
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
			
			int inserted = statement.executeUpdate();
			statement.close();
			
			if(inserted > 0) System.out.println("Successfully Registered!");
			
			search();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void search() {
		
		try {
			connection = DBConnection.getConnection();
			
			System.out.println("\n========SEARCH========");
			System.out.println("\nSearch By:");
			System.out.println("[1] - Passenger Number"
								+ "\n[2] - Name"
								+ "\n[3] - Telephone Number");
			
			int choice;
			
			// input error control
			while(true) {
				try {
					System.out.print("\nChoice: ");
					String input = scan.nextLine();
					choice = Integer.parseInt(input);
					
					if (choice <= 0 || choice > 3) throw new IllegalArgumentException("Invalid input! Please try again.");
					break;
				} catch(IllegalArgumentException e) {
					System.out.println(e.getMessage());
				}
			}
			
			// get passno/name/phone no.
			System.out.print("Input: ");
			ArrayList<Passengers> passengers = getMatches(scan.nextLine(), choice);
			
			// print matches
			for (Passengers passenger : passengers) {
				
				System.out.println("Passno: " + passenger.getPassno()
								+ ", Name: " + passenger.getFullname()
								+ ", Phone: " + passenger.getPhone());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
