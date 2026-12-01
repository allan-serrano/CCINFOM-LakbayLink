package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.ArrayList;

import database.DBConnection;
import models.Operators;

public class OperatorsDAO {
	private static Connection connection = null;
	
	public static void setConnection() throws SQLException{
		if (connection == null || connection.isClosed()) {
			connection = DBConnection.getConnection();
		}
	}
	
	public static int getCount() throws SQLException{
		PreparedStatement statement = connection.prepareStatement(
                "SELECT count(*) AS total FROM operators;");
		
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

	public static ArrayList<Operators> getActiveOperators() throws SQLException {
		PreparedStatement statement;
		
		statement = connection.prepareStatement(
				"SELECT * FROM operators WHERE opstat = 'Active'");
		ResultSet results = statement.executeQuery();
		
		// convert data to objects
		// we do this to prevent data leakage from not closing statements
		ArrayList<Operators> operators = new ArrayList<Operators>();
		while (results.next()) {
			String opno = results.getString("opno");
			String opname = results.getString("opname");
			String phone = results.getString("phone");
			String opstat = results.getString("opstat");
			
			operators.add(new Operators(opno, opname, phone, opstat));
		}
		
		statement.close();
		return operators;
	}

	public static String getOperator(String opno) throws SQLException {
		PreparedStatement statement;
		
		statement = connection.prepareStatement(
				"SELECT opname FROM operators WHERE opno = ?");
		statement.setString(1,opno);
		ResultSet results = statement.executeQuery();
		
		// convert data to objects
		// we do this to prevent data leakage from not closing statements
		String opname = null;
		while (results.next()) {
			opname = results.getString("opname");
	
		}
		
		statement.close();
		return opname;
	}

	public static ArrayList<Operators> getMatches(String input, int choice) throws SQLException {
		PreparedStatement statement;
		
		// 1: Search by operator Status
		// 2: Search by opno
		// 0: get ALL
		switch (choice) {
			case 1:
		        statement = connection.prepareStatement("SELECT * FROM operators WHERE opno = ?");
		        statement.setString(1, input);
		        break;
		    case 2:
				// Statuses are "Active" or "Inactive"
		        statement = connection.prepareStatement("SELECT * FROM operators WHERE opstat = ?");
		        statement.setString(1, input);
		        break;
		    default: case 0:
		        statement = connection.prepareStatement("SELECT * FROM operators");
		        break;
		}
		
		ResultSet results = statement.executeQuery();
		
		ArrayList<Operators> operators = new ArrayList<Operators>();
		while (results.next()) {
			String opno = results.getString("opno");
			String opname = results.getString("opname");
			String phone = results.getString("phone");
			String opstat = results.getString("opstat");
			
			operators.add(new Operators(opno, opname, phone, opstat));
		}
		
		statement.close();
		return operators;
	}
}
