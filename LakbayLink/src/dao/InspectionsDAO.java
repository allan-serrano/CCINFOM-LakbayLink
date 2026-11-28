package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.ArrayList;

import database.DBConnection;
import models.Operators;

public class InspectionsDAO {
	private static Connection connection = null;
	
	public static void setConnection() throws SQLException{
		connection = DBConnection.getConnection();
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
}
