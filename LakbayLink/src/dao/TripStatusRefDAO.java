package dao;

import database.DBConnection;
import models.TripStatusRef;

import java.sql.*;
import java.util.ArrayList;


public class TripStatusRefDAO {
    
    private static Connection connection = null;
    
    public static void setConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
			connection = DBConnection.getConnection();
		}
	}
    
    public ArrayList<TripStatusRef> getAllTripStatuses() throws SQLException {
        String sql = "SELECT statusno, statusname, statusdesc FROM trip_status_ref ORDER BY statusno ASC";
        ArrayList<TripStatusRef> list = new ArrayList<>();
        
        PreparedStatement ps = connection.prepareStatement(sql);
        try (ResultSet rs = ps.executeQuery()){ 
            while(rs.next()){
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public TripStatusRef getStatusByNo(String statusNo) throws SQLException {
        String sql = "SELECT statusno, statusname, statusdesc FROM trip_status_ref WHERE statusno = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        
        ps.setString(1, statusNo);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        }
        
        return null;
    }

    public TripStatusRef getStatusByName(String statusName) throws SQLException {
        String sql = "SELECT statusno, statusname, statusdesc FROM trip_status_ref WHERE statusname = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
             
        ps.setString(1, statusName);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        }
        
        return null;
    }

    public String getStatusNoByName(String statusName) throws SQLException {
        TripStatusRef status = getStatusByName(statusName);
        if (status == null) {
            throw new SQLException("Trip status '" + statusName + "' not found in trip_status_ref.");
        }
        return status.getStatusno();
    }

    private TripStatusRef mapRow(ResultSet rs) throws SQLException {
        TripStatusRef status = new TripStatusRef(rs.getString("statusno"), 
                                                 rs.getString("statusname"),
                                                 rs.getString("statusdesc"));
        return status;
    }
}