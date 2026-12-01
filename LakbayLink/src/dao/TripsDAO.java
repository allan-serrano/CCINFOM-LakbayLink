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
		if (connection == null || connection.isClosed()) {
			connection = DBConnection.getConnection();
		}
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

	
	public static String nextTripNo() throws SQLException {
        String sql = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(tripno, 5) AS UNSIGNED)), 0) AS recent
            FROM trips
            WHERE tripno LIKE 'TRP-%'
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = 1;
            if (rs.next()) {
                next = rs.getInt("recent") + 1;
            }
            return String.format("TRP-%05d", next);
        }
     	// return null;
    }
	
    public static Trips getTripByNo(String tripNo) throws SQLException {
        String sql = """
            SELECT tripno, plateno, orgcode, dstcode, departs, arrives, fare, tripstatno
            FROM trips
            WHERE tripno = ?
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, tripNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return processTrip(rs);
                }
            }
        }
        return null;
    }
    
    //Use this for selecting a particular trip
    
    //Create Function, returns a bool of True 
    // public static boolean createTrip(String plateno, String orgcode, String dstcode, LocalDateTime departs, LocalDateTime arrives, BigDecimal fare, String statusno) throws SQLException {
        
    //     String newTripno = nextTripNo();
    //     trip.setTripno(newTripno);
    //     String sql = """
    //                 INSERT INTO trips (tripno, plateno, orgcode,
    //                                    dstcode, departs, arrive, fare, tripstat)
    //                 VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Scheduled')
    //                 """;
    //     try (PreparedStatement ps = connection.prepareStatement(sql)) {
    //             ps.setString(1, newTripno);
    //             ps.setString(2, trip.getPlateno());
    //             ps.setString(3, trip.getOrgcode()); 
    //             ps.setString(4, trip.getDstcode()); 
    //             ps.setObject(5, trip.getDeparts());
    //             ps.setObject(6, trip.getArrives());
    //             ps.setBigDecimal(7, trip.getFare());
    //             ps.setString(8, trip.getStatusno());
                
    //             return ps.executeUpdate()>0 ;
    //     }
    // }
    
    //Find similar trips
    public static ArrayList<Trips> searchTrips(String tripNo, String opname, String orgCode, 
            String dstCode, LocalDate startDate, LocalDate endDate, String statNo, String busstat, String opstat, String plateno) throws SQLException {

        StringBuilder sql = new StringBuilder(
            "SELECT t.tripno, t.plateno, t.orgcode, t.dstcode, t.departs, t.arrives, t.fare, t.tripstatno "
            +"FROM trips t "
            +"JOIN buses b ON t.plateno = b.plateno "
            +"JOIN operators o on b.opno = o.opno "
            + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (tripNo != null) {
            sql.append("AND t.tripno = ? ");
            params.add(tripNo);
        }
		if (plateno != null) {
            sql.append("AND t.plateno = ? ");
            params.add(plateno);
        }
        if (orgCode != null) {
            sql.append("AND t.orgcode = ? ");
            params.add(orgCode);
        }
        if (dstCode != null) {
            sql.append("AND t.dstcode = ? ");
            params.add(dstCode);
        }
        if (startDate != null) {
            sql.append("AND t.departs >= ? ");
            params.add(startDate.atStartOfDay());
        }
        if (endDate != null) {
            sql.append("AND t.departs < ? ");
            params.add(endDate.plusDays(1).atStartOfDay());
        }
        if (statNo != null) {
            sql.append("AND t.tripstatno = ? ");
            params.add(statNo);
        }
        if (busstat != null) {
            sql.append("AND b.busstat = ? ");
            params.add(busstat);
        }
        if (opstat != null) {
            sql.append("AND o.opstat= ? ");
            params.add(opstat);
        }

        if(opname != null){
            sql.append("AND b.opname= ?");
            params.add(opname);
			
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
        ps.setString(14, original.getStatusref());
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
            LocalDateTime arrives) throws SQLException {
        String sql = 
                    """
                    SELECT COUNT(*) 
                    FROM trips t
                    JOIN trip_status_ref tsr ON t.tripstatno = ts.statusno
                    WHERE t.plateno = ? AND ts.statusname <> 'Canceled' 
                    AND t.departs < ? AND t.arrives > ?;
                    """;                                                    
            PreparedStatement ps = connection.prepareStatement(sql); 
            ps.setString(1, plateNo);
            ps.setTimestamp(2, Timestamp.valueOf(arrives));
            ps.setTimestamp(3, Timestamp.valueOf(departs));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
    }



}

    
   


    
   
