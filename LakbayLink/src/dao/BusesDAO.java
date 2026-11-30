package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDate;
import java.sql.Connection;
import java.util.ArrayList;

import database.DBConnection;
import models.Buses;
import models.Passengers;

public class BusesDAO {
	private static Connection connection = null;
	
	public static void setConnection() throws SQLException{
		connection = DBConnection.getConnection();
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
		      + "FROM buses b LEFT JOIN operators op"
			  +						"ON b.opno = op.opno"
			  + 					"LEFT JOIN trips t "
		      +                 	"ON b.tripno = t.tripno "
			  +						"AND tripstatno IN ('TS-01','TS-02','TS-03','TS-04')"
		      +                 	"AND DATE(t.departs) >= ? "
		      +                 	"AND DATE(t.departs) <= ? "
		      + "GROUP BY b.plateno ";
		if (operatorname != null) {
			sql = sql + "WHERE op.opname LIKE ? ";
		}
		if (category > 0) {
			sql = sql + "WHERE b.bustype = ? ";
		}
		    sql = sql + "ORDER BY op.opname, assignments DESC, p.plateno";



		statement = connection.prepareStatement(sql);
		
		int counter = 2;
		statement.setObject(1, start);
		statement.setObject(2, end);
		if (operatorname != null) {
			counter++;
			statement.setObject(counter, "%" + operatorname + "%");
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
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN operator o ON o.opno = b.opno WHERE operator LIKE ?"); 
				statement.setString(1,input);
				break;

			case 3:
				statement = connection.prepareStatement("SELECT * FROM buses WHERE fleetno = ?"); 
				statement.setString(1,input);
				break;

			case 4:
				statement = connection.prepareStatement("SELECT * FROM buses WHERE bustype = '?'"); 
				int type = Integer.parseInt(input);
				switch(type) { // 1 = Seated, 2 = Sleeper
					case 1: statement.setString(1, "Seated"); break;
					case 2: statement.setString(1, "Sleeper"); break;
				}
				break;
			case 5:
				statement = connection.prepareStatement("SELECT * FROM buses WHERE busstat = '?'"); 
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
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN seated s ON b.plateno = s.plateno WHERE plateno = ?"); 
				statement.setString(1,bus.getPlateno());
				break;

			case "Sleeper":
				statement = connection.prepareStatement("SELECT * FROM buses b LEFT JOIN sleeper sl ON b.plateno = sl.plateno WHERE plateno = ?"); 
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
				statement = connection.prepareStatement("UPDATE buses SET category = ? WHERE plateno = ?;");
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
				statement.setDouble(3,Double.parseDouble(input));
				statement.setString(4,plateno);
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
				statement.setDouble(3,Double.parseDouble(input));
				statement.setString(4,plateno);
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
				statement = connection.prepareStatement("DELETE FROM buses WHERE plateno = ?;");
				statement.setString(1,plateno);
				result = statement.executeUpdate();
				statement = connection.prepareStatement("DELETE FROM seated WHERE plateno = ?;");
				statement.setString(1,plateno);
				statement.executeUpdate();
				statement = connection.prepareStatement("DELETE FROM sleeper WHERE plateno = ?;");
				statement.setString(1,plateno);
				statement.executeUpdate();
			case 1:
				statement = connection.prepareStatement("DELETE FROM seated WHERE plateno = ?;");
				statement.setString(1,plateno);
				result = statement.executeUpdate();
			case 2:
				statement = connection.prepareStatement("DELETE FROM sleeper WHERE plateno = ?;");
				statement.setString(1,plateno);
				result = statement.executeUpdate();
		}

		statement.close();
		return result;
	}
	
}
