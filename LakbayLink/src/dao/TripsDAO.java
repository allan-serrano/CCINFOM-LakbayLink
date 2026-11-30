package dao;

import models.Trips;
import database.DBConnection;
import java.util.*;
import java.sql.*;
import java.time.*;
import java.math.BigDecimal;

public class TripsDAO{
	
    private static Connection connection = null;
    
    public static void setConnection() throws SQLException {
		connection = DBConnection.getConnection();
    }
    	
    private static Trips processTrip(ResultSet rs) throws SQLException{
        return new Trips(
        rs.getString("tripno"),
        rs.getString("plateno"),
        rs.getString("orgcode"),
        rs.getString("dstcode"),
        rs.getObject("departs", LocalDateTime.class),
        rs.getObject("arrives", LocalDateTime.class),
        rs.getBigDecimal("fare"),
        rs.getString("tripstatno"));
    }  
    /**
    Function to create the next trip no upon creating
    The SQL will get the highest valued trip no by getting the string, separating the letters, and getting the numbers
    
    @return a String of the next value to be used
    */
    public static String nextTripNo() throws SQLException{
        String sql = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(tripno, 5) AS UNSIGNED)),0) AS recent
            FROM trips
            WHERE tripno LIKE 'TRP-%'
            """;
        try(PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            
            //Checks if there is a previous record(if the current record is not the first)
            int recent = rs.getInt("recent");
            
            return String.format("TRP-&05d", recent);
        }
    }
    
    public static Trips getTripByNo(String tripNo) throws SQLException {
        String sql =
                """
                                SELECT t*,
                                FROM trips
                                WHERE tripno = ?;
                                """;
        PreparedStatement ps = connection.prepareStatement(sql);
        
        ps.setString(1, tripNo);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Trips trip = new Trips(
                        rs.getString("tripno"),
                        rs.getString("plateno"),
                        rs.getString("orgcode"),
                        rs.getString("dstcode"),
                        rs.getObject("departs", LocalDateTime.class),
                        rs.getObject("arrives", LocalDateTime.class),
                        rs.getBigDecimal("fare"),
                        rs.getString("statno"));
                return trip;
                
            }
        }
        return null;
    }
    
    //Use this for selecting a particular trip
    
    //Create Function, returns a bool of True 
    public static boolean createTrip(Trips trip) throws SQLException {
        
        String newTripno = nextTripNo();
        trip.setTripno(newTripno);
        String sql = """
                    INSERT INTO trips (tripno, plateno, orgcode,
                                       dstcode, departs, arrive, fare, tripstat)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Scheduled')
                    """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, trip.getTripno());
                ps.setString(2, trip.getPlateno());
                ps.setString(3, trip.getOrgcode()); 
                ps.setString(4, trip.getDstcode()); 
                ps.setObject(5, trip.getDeparts());
                ps.setObject(6, trip.getArrives());
                ps.setBigDecimal(7, trip.getFare());
                ps.setString(8, trip.getStatusno());
                
                return ps.executeUpdate()>0 ;
        }
    }
    
    //Find similar trips
    public static List<Trips> searchTrips(String tripNo, List<String> allowedPlateNos, String orgCode, 
            String dstCode, LocalDate startDate, LocalDate endDate, String statNo, String excludeStatNo) throws SQLException {

        StringBuilder sql = new StringBuilder(
            "SELECT tripno, plateno, orgcode, dstcode, departs, arrives, fare, tripstatno "
          + "FROM trips WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (tripNo != null) {
            sql.append("AND tripno = ? ");
            params.add(tripNo);
        }
        if (allowedPlateNos != null) {
            String placeholders = String.join(",", Collections.nCopies(allowedPlateNos.size(), "?"));
            sql.append("AND plateno IN (").append(placeholders).append(") ");
            params.addAll(allowedPlateNos);
        }
        if (orgCode != null) {
            sql.append("AND orgcode = ? ");
            params.add(orgCode);
        }
        if (dstCode != null) {
            sql.append("AND dstcode = ? ");
            params.add(dstCode);
        }
        if (startDate != null) {
            sql.append("AND departs >= ? ");
            params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        }
        if (endDate != null) {
            sql.append("AND departs < ? ");
            params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        }
        if (statNo != null) {
            sql.append("AND tripstatno = ? ");
            params.add(statNo);
        }
        if (excludeStatNo != null) {
            sql.append("AND tripstatno <> ? ");
            params.add(excludeStatNo);
        }

        sql.append("ORDER BY departs ASC, tripno ASC");

        ArrayList<Trips> results = new ArrayList<>();
        
        PreparedStatement ps = connection.prepareStatement(sql.toString());
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(processTrip(rs));
            }
        }
        
        
        return results;
    }
         
    
    public boolean updateTrip(Trips updated, Trips original) throws SQLException {
        String sql = """
                    UPDATE trips 
                    SET plateno = ?, 
                        orgcode = ?, 
                        dstcode = ?, 
                        departs = ?, 
                        arrives = ?, 
                        fare = ? 
                    WHERE 
                        tripno = ? 
                    AND plateno = ? 
                    AND orgcode = ? 
                    AND dstcode = ? 
                    AND departs = ? 
                    AND arrives = ? 
                    AND fare = ? 
                    AND tripstatno = ?
                    """;
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, updated.getPlateno());
        ps.setString(2, updated.getOrgcode());
        ps.setString(3, updated.getDstcode());
        ps.setTimestamp(4, Timestamp.valueOf(updated.getDeparts()));
        ps.setTimestamp(5, Timestamp.valueOf(updated.getArrives()));
        ps.setBigDecimal(6, updated.getFare());
        
        ps.setString(7, original.getTripno());
        ps.setString(8, original.getPlateno());
        ps.setString(9, original.getOrgcode());
        ps.setString(10, original.getDstcode());
        ps.setTimestamp(11, Timestamp.valueOf(original.getDeparts()));
        ps.setTimestamp(12, Timestamp.valueOf(original.getArrives()));
        ps.setBigDecimal(13, original.getFare());
        ps.setString(14, original.getStatusno());
            return ps.executeUpdate() > 0;
    }


    //NOTE: Implement rules in the Service one before executing this
    public static boolean deleteTrip(String tripNo) throws SQLException {
        String sql = """
                DELETE 
                FROM trips 
                WHERE tripno = ?;
                    """;
                                                
        try(PreparedStatement ps = connection.prepareStatement(sql)){
        
            ps.setString(1, tripNo);
            return ps.executeUpdate() > 0;
        }
    }
    
    
    public boolean updateTripStatus(String tripNo, String newStatNo, String expectedCurrentStatNo) throws SQLException {
        String sql = """
                     UPDATE trips 
                     SET tripstatno = ? 
                     WHERE tripno = ? 
                     AND tripstatno = ?;
                     """;
        
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, newStatNo);
            ps.setString(2, tripNo);
            ps.setString(3, expectedCurrentStatNo);
            return ps.executeUpdate() > 0;
        
    }

    public static boolean hasOverlappingTrips(String plateNo, LocalDateTime departs,
            LocalDateTime arrives, String excludeTripNo) throws SQLException {
        String sql = 
                    """
                    SELECT COUNT(*) 
                    FROM trips t
                    JOIN trip_status_ref tsr ON t.tripstatno = ts.statusno
                    WHERE t.plateno = ? AND tsr.statusname <> 'Canceled' 
                    AND t.tripno <> COALESCE(?, '') 
                    AND t.departs < ? AND t.arrives > ?;
                    """;                                                    
            PreparedStatement ps = connection.prepareStatement(sql); 
            ps.setString(1, plateNo);
            ps.setString(2, excludeTripNo);
            ps.setTimestamp(3, Timestamp.valueOf(arrives));
            ps.setTimestamp(4, Timestamp.valueOf(departs));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
    }

    //Helps to 

}

    
   
