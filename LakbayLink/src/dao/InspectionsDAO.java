package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.ArrayList;
import java.time.*;

import database.DBConnection;
import models.Inspections;

public class InspectionsDAO {
	private static Connection connection = null;
	
	public static void setConnection() throws SQLException{
		if (connection == null || connection.isClosed()) {
			connection = DBConnection.getConnection();
		}
	}
	
	public static int getCount() throws SQLException{
		PreparedStatement statement = connection.prepareStatement(
                "SELECT count(*) AS total FROM sleeperchecks;");
		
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
		PreparedStatement statement = connection.prepareStatement("SELECT checkno FROM sleeperchecks ORDER BY checkno DESC");
		ResultSet results = statement.executeQuery();

		// Get the top integer.
		int nextNumber = 1; // if table is empty
        if (results.next()) {
            String topId = results.getString("checkno"); // get the top
            int currentMax = Integer.parseInt(topId.substring(4));
            nextNumber = currentMax + 1;
		}
		
		return "CHK-" + String.format("%05d", nextNumber);
	}

	public static int insert(
		String plateno, 
		LocalDate checkdt, 
		String checker, 
		int result, 
		String notes
	) throws SQLException { // result is 0: Fail, 1: Pass
		PreparedStatement statement = null;

		// inserts into main Inspection Table
		if (notes != null) {
			statement = connection.prepareStatement("INSERT INTO sleeperchecks(checkno, plateno, checkdt, checker, result, notes) VALUES (?, ?, ?, ?, ?, ?)");
			statement.setString(1, generateID());
			statement.setString(2, plateno);
			statement.setObject(3, checkdt);
			statement.setString(4, checker);
			switch(result) { // 0 = Fail, 1 = Pass
				case 0: statement.setString(5, "Fail"); break;
				case 1: statement.setString(5, "Pass"); break;
			}
			statement.setString(6, notes);
		}
		else {
			statement = connection.prepareStatement("INSERT INTO sleeperchecks(checkno, plateno, checkdt, checker, result) VALUES (?, ?, ?, ?, ?)");
			statement.setString(1, generateID());
			statement.setString(2, plateno);
			statement.setObject(3, checkdt);
			statement.setString(4, checker);
			switch(result) { // 1 = Fail, 2 = Pass
				case 0: statement.setString(5, "Fail"); break;
				case 1: statement.setString(5, "Pass"); break;
			}
		}
		

		int res = statement.executeUpdate();

		statement.close();

		return res;
	}

	public static ArrayList<Inspections> getmatches(
		String input,
		int choice,
		String input2
	) throws SQLException {
		PreparedStatement statement = null;

		// Determine the matching condition
		// 0: Get All
		// 1: Search via checkno
		// 2: Search via plateno
		// 3: Search via checker
		// 4: Search via result
		// 5: Search via checkdate BETWEEN
		switch (choice) {
			case 1:
				statement = connection.prepareStatement("SELECT * FROM sleeperchecks WHERE checkno = ? ORDER BY checkdt DESC, checkno"); 
				statement.setString(1,input);
				break;

			case 2:
				statement = connection.prepareStatement("SELECT * FROM sleeperchecks WHERE plateno = ? ORDER BY checkdt DESC, checkno"); 
				statement.setString(1,input);
				break;

			case 3:
				statement = connection.prepareStatement("SELECT * FROM sleeperchecks WHERE checker LIKE ? ORDER BY checkdt DESC, checkno"); 
				statement.setString(1,"%" + input + "%");
				break;
			case 4:
				statement = connection.prepareStatement("SELECT * FROM sleeperchecks WHERE result = ? ORDER BY checkdt DESC, checkno"); 
				switch(Integer.parseInt(input)) { // 1: Fail, 2: Pass
					case 1: statement.setString(1, "Fail"); break;
					case 2: statement.setString(1, "Pass"); break;
				}
				break;
			case 5:
				statement = connection.prepareStatement("SELECT * FROM sleeperchecks WHERE checkdt >= ? AND checkdt <= ? ORDER BY checkdt DESC, checkno"); 
				statement.setObject(1,input);
				statement.setObject(2,input2);
				break;
			case 0:
				statement = connection.prepareStatement("SELECT * FROM sleeperchecks ORDER BY checkdt DESC, checkno"); 
				break;
		}
		ResultSet results = statement.executeQuery();
		ArrayList<Inspections> sleeperChecks = new ArrayList<Inspections>();

		// Convert to arraylist
		while (results.next()) {
			String checkno = results.getString("checkno");
			String plateno = results.getString("plateno");
			LocalDate checkdt = results.getObject("checkdt",LocalDate.class);
			String checker = results.getString("checker");
			String result = results.getString("result");
			String note = results.getString("notes");
			
			sleeperChecks.add(new Inspections(checkno,plateno,checkdt,checker,result,note));
		}
		

		statement.close();
		return sleeperChecks;
	}

	public static ArrayList<Inspections> getChecksBetweenTrips(
		String input,
		Inspections check,
		String input2
	) throws SQLException {
		PreparedStatement statement = null;

		// Determine the matching condition
		// 0: Get All
		// 1: Search via checkno
		// 2: Search via plateno
		// 3: Search via checker
		// 4: Search via result
		// 5: Search via checkdate BETWEEN
		statement = connection.prepareStatement("SELECT * FROM sleeperchecks WHERE checkdt >= ? AND checkdt <= ? AND plateno = ? AND checkno <> ? ORDER BY checkdt DESC, checkno"); 
		statement.setObject(1,input);
		statement.setObject(2,input2);
		statement.setObject(3,check.getPlateno());
		statement.setObject(4,check.getCheckno());
		ResultSet results = statement.executeQuery();
		ArrayList<Inspections> sleeperChecks = new ArrayList<Inspections>();

		// Convert to arraylist
		while (results.next()) {
			String checkno = results.getString("checkno");
			String plateno1 = results.getString("plateno");
			LocalDate checkdt = results.getObject("checkdt",LocalDate.class);
			String checker = results.getString("checker");
			String result = results.getString("result");
			String note = results.getString("notes");
			
			sleeperChecks.add(new Inspections(checkno,plateno1,checkdt,checker,result,note));
		}
		

		statement.close();
		return sleeperChecks;
	}

	public static int update(String input, String checkno, int choice) throws SQLException {
		PreparedStatement statement = null;
		// Determine the Update condition
		// 1: Update checkdt
		// 2: Update checker
		// 3: Update result
		// 4: Update notes
		switch (choice) {
			case 1:
				statement = connection.prepareStatement("UPDATE sleeperchecks SET checkdt = ? WHERE checkno = ?"); 
				statement.setObject(1,input);
				statement.setString(2,checkno);
				break;

			case 2:
				statement = connection.prepareStatement("UPDATE sleeperchecks SET checker = ? WHERE checkno = ?"); 
				statement.setString(1,input);
				statement.setString(2,checkno);
				break;

			case 3:
				statement = connection.prepareStatement("UPDATE sleeperchecks SET result = ? WHERE checkno = ?"); 
				switch (Integer.parseInt(input)) {
					// 0: Fail, 1: Pass
					case 0: statement.setString(1,"Fail"); break;
					case 1: statement.setString(1,"Pass"); break;
				}
				statement.setString(2,checkno);
				break;

			case 4:
				statement = connection.prepareStatement("UPDATE sleeperchecks SET notes = ? WHERE checkno = ?"); 
				statement.setString(1,input);
				statement.setString(2,checkno);
				break;
		}
		int result = statement.executeUpdate();

		statement.close();
		return result;
	}

	public static int delete(String checkno) throws SQLException {
		PreparedStatement statement = null;
		// Delete
		statement = connection.prepareStatement("DELETE FROM sleeperchecks WHERE checkno = ?;");
		statement.setString(1,checkno);
		int result = statement.executeUpdate();

		statement.close();
		return result;
	}
}
