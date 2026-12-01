package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.sql.Connection;
import java.util.ArrayList;

import database.DBConnection;
import models.Buses;

public class BusesDAO {
	private static Connection connection = null;
	
	public static void setConnection() throws SQLException{
		if (connection == null || connection.isClosed()) {
			connection = DBConnection.getConnection();
		}
	}
	
	public static int getCount() throws SQLException{
		PreparedStatement statement = connection.prepareStatement(
                "SELECT count(*) AS total FROM buses;");
		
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


	public static int insert(
		String plateno, 
		String opno, 
		String fleetno, 
		int bustype, 
		int capacity, 
		int busstat,
		double info1,
		double info2
	) throws SQLException {
		PreparedStatement statement = null;

		// inserts into main Bus Table
		statement = connection.prepareStatement("INSERT INTO buses(plateno, opno, fleetno, bustype, capacity, busstat) VALUES (?, ?, ?, ?, ?, ?)");
		statement.setString(1, plateno);
		statement.setString(2, opno);
		statement.setString(3, fleetno);
		switch(bustype) { // 1 = Seated, 2 = Sleeper
			case 1: statement.setString(4, "Seated"); break;
			case 2: statement.setString(4, "Sleeper"); break;
		}
		statement.setInt(5, capacity);
		switch(busstat) { // 1 = Active, 2 = Maintenance, 3 = Retired
			case 1: statement.setString(6, "Active"); break;
			case 2: statement.setString(6, "Maintenance"); break;
			case 3: statement.setString(6, "Retired"); break;
		}

		int res = statement.executeUpdate();
		
		// Inserts into the respective Specialization Tables
		switch (bustype) {
			case 1: 
				statement = connection.prepareStatement("INSERT INTO seated(plateno, pitchcm, recldeg) VALUES (?,?,?)");
				break;
			case 2:
				statement = connection.prepareStatement("INSERT INTO sleeper(plateno, berthlen, berthwid) VALUES (?,?,?)");
				break;
		}
		statement.setString(1,plateno);
		statement.setDouble(2,info1);
		statement.setDouble(3,info2);
		statement.executeUpdate();

		statement.close();

		return res;
	}


	public static int insertSubTable(
		String plateno,
		int bustype, 
		double info1,
		double info2
	) throws SQLException {
		PreparedStatement statement = null;

		// inserts into main Bus Table
		
		// Inserts into the respective Specialization Tables
		switch (bustype) {
			case 1: 
				statement = connection.prepareStatement("INSERT INTO seated(plateno, pitchcm, recldeg) VALUES (?,?,?)");
				break;
			case 2:
				statement = connection.prepareStatement("INSERT INTO sleeper(plateno, berthlen, berthwid) VALUES (?,?,?)");
				break;
		}
		statement.setString(1,plateno);
		statement.setDouble(2,info1);
		statement.setDouble(3,info2);
		int res = statement.executeUpdate();

		statement.close();

		return res;
	}

	public static ArrayList<Buses> fleetSummaryReport(LocalDate start, LocalDate end, String operatorname, int category, int minimum) throws SQLException {
		PreparedStatement statement;
		String sql = 
			  "SELECT b.*, op.opname, COUNT(t.tripno) AS assignments "
		      + "FROM buses b LEFT JOIN operators op "
			  +						"ON b.opno = op.opno "
			  + 					"LEFT JOIN trips t "
		      +                 	"ON b.plateno = t.plateno "
			  +						"AND tripstatno IN ('TS01','TS02','TS03','TS04')"
			  + "WHERE DATE(t.departs) >= ? "
		      + "AND DATE(t.departs) <= ? ";
		if (operatorname != null) {
			sql = sql + "AND op.opname LIKE ? ";
		}
		if (category > 0) {
			sql = sql + "AND b.bustype = ? ";
		}
			sql = sql + "GROUP BY b.plateno ";
		    sql = sql + "ORDER BY op.opname, assignments DESC, b.plateno";



		statement = connection.prepareStatement(sql);
		
		int counter = 2;
		statement.setObject(1, start);
		statement.setObject(2, end);
		if (operatorname != null) {
			counter++;
			statement.setString(counter, "%" + operatorname + "%");
		}
		if (category > 0) {
			counter++;
			String str = null;
			switch (category) {
				case 1: str = "Seated"; break;
				case 2: str = "Sleeper"; break;
			}
			statement.setString(counter, str);
		}
		
		ResultSet results = statement.executeQuery();
		
		ArrayList<Buses> buses = new ArrayList<Buses>();
		while(results.next()) {
			String plateno = results.getString("plateno");
			String operator = results.getString("opname");
			String bustype = results.getString("bustype");
			int capacity = results.getInt("capacity");
			int assignments = results.getInt("assignments");
			
			if (assignments >= minimum) buses.add(new Buses(plateno,operator,bustype,capacity,assignments));
		}
		
		statement.close();
		return buses;
	}


	public static ArrayList<Buses> getmatches(
		String input,
		int choice
	) throws SQLException {
		PreparedStatement statement = null;

		// Determine the matching condition
		// 0: Get All
		// 1: Search via plateno
		// 2: Search via opno
		// 3: Search via fleetno
		// 4: Search via bustype
		// 5: Search via status
		switch (choice) {
			case 1:
				statement = connection.prepareStatement("SELECT * FROM buses WHERE plateno = ?"); 
				statement.setString(1,input);
				break;

			case 2:
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN operators o ON o.opno = b.opno WHERE opname LIKE ?"); 
				statement.setString(1,"%" + input + "%");
				break;

			case 3:
				statement = connection.prepareStatement("SELECT * FROM buses WHERE fleetno = ?"); 
				statement.setString(1,input);
				break;

			case 4:
				statement = connection.prepareStatement("SELECT * FROM buses WHERE bustype = ?"); 
				int type = Integer.parseInt(input);
				switch(type) { // 1 = Seated, 2 = Sleeper
					case 1: statement.setString(1, "Seated"); break;
					case 2: statement.setString(1, "Sleeper"); break;
				}
				break;
			case 5:
				statement = connection.prepareStatement("SELECT * FROM buses WHERE busstat = ?"); 
				int status = Integer.parseInt(input);
				switch(status) { // 1 = Active, 2 = Maintenance, 3 = Retired
					case 1: statement.setString(1, "Active"); break;
					case 2: statement.setString(1, "Maintenance"); break;
					case 3: statement.setString(1, "Retired"); break;
				}
				break;
			case 0:
				statement = connection.prepareStatement("SELECT * FROM buses");
		}
		ResultSet result = statement.executeQuery();
		ArrayList<Buses> buses = new ArrayList<Buses>();

		// Convert to arraylist
		while (result.next()) {
			String plateno = result.getString("plateno");
			String opno = result.getString("opno");
			String fleetno = result.getString("fleetno");
			String bustype = result.getString("bustype");
			int capacity = result.getInt("capacity");
			String busstat = result.getString("busstat");
			
			buses.add(new Buses(plateno,opno,fleetno,bustype,capacity,busstat));
		}
		

		statement.close();
		return buses;
	}

	public static ArrayList<Buses> opnoFleetValidation(String opno, String fleetno) throws SQLException{
		PreparedStatement statement = null;
		ArrayList<Buses> buses = new ArrayList<Buses>();
		statement = connection.prepareStatement("SELECT * FROM buses WHERE opno = ? AND fleetno = ?"); 
		statement.setString(1,opno);
		statement.setString(2,fleetno);

		ResultSet result = statement.executeQuery();
		while (result.next()) {
			String plateno = result.getString("plateno");
			String opno1 = result.getString("opno");
			String fleetno1 = result.getString("fleetno");
			String bustype = result.getString("bustype");
			int capacity = result.getInt("capacity");
			String busstat = result.getString("busstat");
			
			buses.add(new Buses(plateno,opno1,fleetno1,bustype,capacity,busstat));
		}

		return buses;
	}

	/**
	 * gets the capacity of a single bus with x plateno
	 * @param plateno
	 * @return capacity of the bus as Int, returns -1 if the bus doesn't exist
	 * @throws SQLException
	 */
	public static int getCapacity(String plateno) throws SQLException{
		PreparedStatement statement = null;
		statement = connection.prepareStatement("SELECT capacity FROM buses WHERE plateno = ?"); 
		statement.setString(1, plateno);

		try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return result.getInt("capacity");
            }
        }

		return -1;
	}

	/**
	 * gets the Status of a single bus with x plateno
	 * @param plateno
	 * @return status of the bus as string, returns null if the bus doesn't exist
	 * @throws SQLException
	 */
	public static String getStatus(String plateno) throws SQLException{
		PreparedStatement statement = null;
		statement = connection.prepareStatement("SELECT status FROM buses WHERE plateno = ?"); 
		statement.setString(1, plateno);

		try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return result.getString("status");
            }
        }

		return null;
	}


	public static ArrayList<Buses> getmatchesWithSubtables(
		String input,
		int choice
	) throws SQLException {
		PreparedStatement statement = null;

		// Determine the matching condition
		// 0: Get All
		// 1: Search via plateno
		// 2: Search via opno
		// 3: Search via fleetno
		// 4: Search via bustype
		// 5: Search via status
		switch (choice) {
			case 1:
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE plateno = ?"); 
				statement.setString(1,input);
				break;

			case 2:
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno LEFT JOIN operator o ON o.opno = b.opno WHERE operator LIKE ?"); 
				statement.setString(1,input);
				break;

			case 3:
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE fleetno = ?"); 
				statement.setString(1,input);
				break;

			case 4:
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE bustype = '?'"); 
				int type = Integer.parseInt(input);
				switch(type) { // 1 = Seated, 2 = Sleeper
					case 1: statement.setString(1, "Seated"); break;
					case 2: statement.setString(1, "Sleeper"); break;
				}
				break;
			case 5:
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE busstat = '?'"); 
				int status = Integer.parseInt(input);
				switch(status) { // 1 = Active, 2 = Maintenance, 3 = Retired
					case 1: statement.setString(1, "Active"); break;
					case 2: statement.setString(1, "Maintenance"); break;
					case 3: statement.setString(1, "Retired"); break;
				}
				break;
			case 0:
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno LEFT JOIN sleeper sl ON b.plateno = sl.plateno"); 
		}
		ResultSet result = statement.executeQuery();
		ArrayList<Buses> buses = new ArrayList<Buses>();

		// Convert to arraylist
		while (result.next()) {
			String plateno = result.getString("plateno");
			String opno = result.getString("opno");
			String fleetno = result.getString("fleetno");
			String bustype = result.getString("bustype");
			int capacity = result.getInt("capacity");
			String busstat = result.getString("busstat");
			
			double info1;
			double info2;
			switch (bustype) {
				default: case "Seated":
					info1 = result.getDouble("pitchcm");
					info2 = result.getDouble("recldeg");
					break;
				case "Sleeper":
					info1 = result.getDouble("berthlen");
					info2 = result.getDouble("berthwid");
			}
			
			buses.add(new Buses(plateno,opno,fleetno,bustype,capacity,busstat,info1,info2));
		}
		

		statement.close();
		return buses;
	}


	public static Buses getSubtable(
		Buses bus
	) throws SQLException {
		PreparedStatement statement = null;

		// Determine the matching condition
		// 0: Get All
		// 1: Search via plateno
		// 2: Search via opno
		// 3: Search via fleetno
		// 4: Search via bustype
		// 5: Search via status
		switch (bus.getbustype()) {
			case "Seated":
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno WHERE b.plateno = ?"); 
				statement.setString(1,bus.getPlateno());
				break;

			case "Sleeper":
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE b.plateno = ?"); 
				statement.setString(1,bus.getPlateno());
				break;
		}

		ResultSet result = statement.executeQuery();

		while (result.next()) {
			
			switch (bus.getbustype()) {
				default: case "Seated":
					bus.setPitchcm(result.getDouble("pitchcm"));
					bus.setRecldeg(result.getDouble("recldeg"));
					break;
				case "Sleeper":
					bus.setBerthlen(result.getDouble("berthlen"));
					bus.setBerthwid(result.getDouble("berthwid"));
			}
		}

		statement.close();
		return bus;
	}


	public static int update(String input, String plateno, int choice, int categoryMode) throws SQLException {
		PreparedStatement statement = null;
		// inserts into main Bus Table
		switch (choice) {
			case 1:
				statement = connection.prepareStatement("UPDATE buses SET bustype = ? WHERE plateno = ?;");
				switch (Integer.parseInt(input)) {
					// 1 = Seated, 2 = Sleeper
					case 1: statement.setString(1,"Seated"); break;
					case 2: statement.setString(1,"Sleeper"); break;
				}
				statement.setString(2,plateno);
				break;
			case 2:
				statement = connection.prepareStatement("UPDATE buses SET capacity = ? WHERE plateno = ?;");
				int cap = Integer.parseInt(input);
				statement.setInt(1, cap);
				statement.setString(2,plateno);
				break;
			case 3:
				statement = connection.prepareStatement("UPDATE buses SET busstat = ? WHERE plateno = ?;");
				switch (Integer.parseInt(input)) {
					// 1 = Active, 2 = Maintenance, 3 = Retired
					case 1: statement.setString(1, "Active"); break;
					case 2: statement.setString(1, "Maintenance"); break;
					case 3: statement.setString(1, "Retired"); break;
				}
				statement.setString(2,plateno);
				break;
			case 4:
				switch (categoryMode) { // 1 = Seated, 2 = Sleeper
					case 1:
						statement = connection.prepareStatement("UPDATE seated SET pitchcm = ? WHERE plateno = ?;");
						break;
					case 2:
						statement = connection.prepareStatement("UPDATE sleeper SET berthlen = ? WHERE plateno = ?;");
						break;
				}
				statement.setDouble(1,Double.parseDouble(input));
				statement.setString(2,plateno);
				break;
			case 5: 
				switch (categoryMode) { // 1 = Seated, 2 = Sleeper
					case 1:
						statement = connection.prepareStatement("UPDATE seated SET recldeg = ? WHERE plateno = ?;");
						break;
					case 2:
						statement = connection.prepareStatement("UPDATE sleeper SET berthwid = ? WHERE plateno = ?;");
						break;
				}
				statement.setDouble(1,Double.parseDouble(input));
				statement.setString(2,plateno);
				break;
		}
		int result = statement.executeUpdate();

		statement.close();
		return result;
	}


	public static int delete(String plateno, int choice) throws SQLException {
		PreparedStatement statement = null;

		// Choice determines whether we
		// 0: Delete all related rows (buses, sleeper, seated)
		// 1: delete row in seated
		// 2: delete row in sleeper
		int result;
		switch (choice) {
			default: case 0:
				statement = connection.prepareStatement("DELETE FROM seated WHERE plateno = ?;");
				statement.setString(1,plateno);
				statement.executeUpdate();
				statement = connection.prepareStatement("DELETE FROM sleeper WHERE plateno = ?;");
				statement.setString(1,plateno);
				statement.executeUpdate();
				statement = connection.prepareStatement("DELETE FROM buses WHERE plateno = ?;");
				statement.setString(1,plateno);
				result = statement.executeUpdate();
				break;
			case 1:
				statement = connection.prepareStatement("DELETE FROM seated WHERE plateno = ?;");
				statement.setString(1,plateno);
				result = statement.executeUpdate();
				break;
			case 2:
				statement = connection.prepareStatement("DELETE FROM sleeper WHERE plateno = ?;");
				statement.setString(1,plateno);
				result = statement.executeUpdate();
				break;
		}

		statement.close();
		return result;
	}
	
}
