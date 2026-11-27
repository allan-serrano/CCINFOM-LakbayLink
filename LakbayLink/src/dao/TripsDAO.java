package dao;

import models.Trips;
import database.DBConnection;
import java.util.*;
import java.sql.*;
import java.time.*;
import java.math.*;

public class TripsDAO{
	
    public TripsDAO(){}
    
    /**
    Function to create the next trip no upon creating
    The SQL will get the highest valued trip no by getting the string, separating the letters, and getting the numbers
    
    @return a String of the next value to be used
    */
    public String nextTripNo(Connection conn) throws SQLException{
        String sql = """
            SELECT MAX(CAST(SUBSTRING(tripno, 5) AS UNSIGNED)) AS recent
            FROM trips
            WHERE tripno LIKE 'TRP-%'
            FOR UPDATE
            """;
        try(PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            
            //Checks if there is a previous record(if the current record is not the first)
            if(rs.next()){
                int recent = rs.getInt("recent");
                return String.format("TRP-&05d", recent + 1);
            } 
        }
        // Assumes no initial trip has been made
        return "TRP-0001";
    }
    
    
    
    /*
    public boolean hasActiveBookings(Connection conn, String plateno){
            
        return false;   
        } 
    */
 
    
     //////////////////////////CRUD SECTION///////////////////
    
    //Create
    public String createTrip(Trips trip) throws SQLException {
        
        try (Connection conn = DBConnection.getConnection()) {
                String newTripno = nextTripNo(conn);
                trip.setTripno(newTripno);  
                trip.setStatusref("TS_01");
                String sql = """
                    INSERT INTO trips (tripno, plateno, orgcode,
                                       dstcode, departs, arrive, fare, tripstat)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Scheduled')
                    """;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, trip.getTripno());
                    ps.setString(2, trip.getPlateno());
                    ps.setString(3, trip.getOrgcode());
                    ps.setString(4, trip.getDstcode());
                    ps.setTimestamp(5, Timestamp.valueOf(trip.getDeparts()));
                    ps.setTimestamp(6, Timestamp.valueOf(trip.getArrives()));
                    ps.setBigDecimal(7, trip.getFare());
                    ps.setString(8, trip.getStatusref());
                    ps.executeUpdate();
                }
                conn.commit();
                return newTripno;
            }
            
        }
    
    """
    SELECT t.*, o.opname, CONCAT(org.locationname, ', ', org.locationcity) AS origin, CONCAT(dst.locationname, ', ', dst.locationcity) AS destination, ts.statusname
    FROM trips t
        JOIN buses b ON t.plateno = b.plateno
        JOIN operators o ON b.opno = o.opno
        JOIN location_ref org ON t.orgcode = org.locationcode
        JOIN location_ref dst ON t.dstcode = dst.locationcode
        JOIN status_ref sr ON t.tripstatno = sr.statusno
        WHERE t.tripno = ?;
    """
    
    
    public Trips getTripByNo(String tripNo) throws SQLException {
        String sql = 
                """                                    
                SELECT t.*,
                FROM trips
                WHERE tripno = ?;
                """;
    
        try (Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tripNo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                Trips trip = new Trips();
                
                trip.setTripno(rs.getString("tripno"));
                trip.setPlateno(rs.getString("plateno"));
                trip.setOrgcode(rs.getString("orgcode"));
                trip.setDstcode(rs.getString("dstcode"));
                trip.setDeparts(rs.getTimestamp("departs"));
                trip.setArrives(rs.getTimestamp("arrives"));
                trip.setFare(rs.getBigDecimal("fare"));
                trip.setStatusref(rs.getString(("statno")));
                
                return trip;
                }
            }
        }
    return null;
    }
    
    
    public ArrayList<Trips> searchTrips(String tripno, String operatorname, String orgname, String orgcity, String dstname, String dstcity, Timestamp departsL, Timestamp departsH, String tripstatname) throws SQLException
    {       
        try(Connection conn = DBConnection.getConnection()){
            var sb = new StringBuilder();
            
            sb.append(
                """
                SELECT t.tripno, o.opname, b.fleetno, b.bustype, b.capacity,
                org.locationname AS orgname, org.locationcity AS orgcity,
                dst.locationname AS dstname, dst.locationcity AS dstcity, ts.statusname 
                FROM trips t 
                JOIN buses b ON t.plateno = b.plateno 
                JOIN operators o ON b.opno = o.opno 
                JOIN location_ref org ON t.orgcode = org.locationcode 
                JOIN location_ref dst ON t.dstcode = dst.locationcode 
                JOIN trip_status_ref ts ON t.tripstatno = tsr.statusno 
                WHERE 1=1
                """);
                
                if(tripno != null){
                    sb.append(" AND t.tripno = ?");
                }
                if(operatorname != null){
                    sb.append(" AND o.opname = ?");
                }
                if(orgname != null){
                    sb.append(" AND orgname = ?");
                }      
                if(orgcity != null){
                    sb.append(" AND sorgcity = ?");
                }  
                if(dstname != null){
                    sb.append(" AND dstname = ?");
                }  
                if(dstcity != null){
                    sb.append(" AND dstcity = ?");
                }  
               
                if(departsL != null){
                    sb.append(" AND departs >= ?");
                }
                
                if(departsH != null){
                    sb.append(" AND departs < ?");
                }
                
                if(tripstatno != null){
                    sb.append(" AND tripstatname = ?");
                }
  
                    
                String sql = sb.toString();
                
                PreparedStatement ps = conn.prepareStatement(sql);
            
        }
    }
            
    public boolean updateTripString (tripNo, String opNo, String orgCode, String dstCode,LocalDate startDate, LocalDate endDate, String statNo) throws SQLException {
        
        String sql = """
                     Update Trips
                     Set
                     
                     """;
        
        PreparedStatement ps = conn.prepareStatement(sql);
        
        
        return  ps.executeUpdate();
    }
            

    //NOTE: Implement rules in the Service one before executing this
    public boolean deleteTrip(String tripNo) throws SQLException {
    String sql = """
                DELETE 
                FROM trips 
                WHERE tripno = ?;
                    """;
                                                
    try (Connection conn = DBConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, tripNo);
            return ps.executeUpdate() > 0;
        }
    }
}