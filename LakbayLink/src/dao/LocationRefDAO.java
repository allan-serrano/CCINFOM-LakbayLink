package dao;

import database.DBConnection;
import models.LocationRef;

import java.sql.*;
import java.util.ArrayList;


public class LocationRefDAO {
    
    private static Connection connection = null;
    
    public static void setConnection() throws SQLException {
	connection = DBConnection.getConnection();
    }
    
    public static ArrayList<LocationRef> getAllLocations() throws SQLException {
        String sql = "SELECT locationcode, locationname, locationcity FROM location_ref ORDER BY locationcity ASC, locationname ASC";
        ArrayList<LocationRef> list = new ArrayList<>();

        try(PreparedStatement ps = connection.prepareStatement(sql)){
            try(ResultSet rs = ps.executeQuery()){ 
                while(rs.next()){
                    list.add(mapRow(rs));
                } 
           }
        }   
        return list;
    }

    public LocationRef getLocationByCode(String locationCode) throws SQLException {
        String sql = """
                     SELECT locationcode, locationname, locationcity 
                     FROM location_ref WHERE locationcode = ?
                     """;
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, locationCode);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        }
        
        return null;
    }

    public boolean createLocation(LocationRef location) throws SQLException {
        String sql = "INSERT INTO location_ref (locationcode, locationname, locationcity) VALUES (?, ?, ?)";
        
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, location.getLocationCode());
        ps.setString(2, location.getLocationName());
        ps.setString(3, location.getLocationCity());
        
        return ps.executeUpdate() > 0;
    }

    public boolean updateLocation(LocationRef location) throws SQLException {
        String sql = "UPDATE location_ref SET locationname = ?, locationcity = ? WHERE locationcode = ?";
  
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, location.getLocationName());
            ps.setString(2, location.getLocationCity());
            ps.setString(3, location.getLocationCode());
            return ps.executeUpdate() > 0;
    }
    
    private static LocationRef mapRow(ResultSet rs) throws SQLException {
        LocationRef location = new LocationRef(rs.getString("locationcode"),
                                               rs.getString("locationname"),
                                               rs.getString("locationcity")
                                                );
       return location;
    }
    
    public void displayStatusFormat(){
        System.out.println("""
                           Scheduled ->Departed [IF after departure time] OR Canceled [If no active bookings]
                           Departed -> Completed [IF after arrive time]
                           """);        
    }
    
    
}