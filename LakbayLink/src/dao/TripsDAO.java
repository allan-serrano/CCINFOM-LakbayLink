package dao;

import models.Trips;
import database.DBConnection;
import java.util.*;
import java.sql.*;
import java.time.*;
import java.math.*;

public class TripsDAO{
	
    public TripsDAO(){
        
    }
    
    /**
    Function to create the next tripno upon creating
    The SQL will get the highest valued trip no by getting the string, separating the letters, and getting the numbers
    
    @return a String of the next value to be used
    */
    public String nextTripNo(Connection conn) throws SQLException{
        String sql = """
            SELECT MAX(CAST(SUBSTRING(tripno, 5) AS UNSIGNED)) AS recent
            FROM Trips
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
   
    
    //////////////////////////CRUD SECTION///////////////////
  
    
    public boolean eligibleBus(Connection conn, String plateno, LocalDateTime departs){
        
    
        
        if
                
        
                
        return true;
    }
    
     
    
    //Create
    public String createTrip(Trips trip) throws SQLException {
        
        try (Connection conn = DBConnection.getConnection()) {
            
            conn.setAutoCommit(false);
            try {
                
                if (!isBusEligible(conn, trip.getPlateno(), trip.getDeparts())) {
                    throw new SQLException("Selected Bus in inelligible");
                }
                if (hasOverlappingTrip(conn, trip.getPlateno(), trip.getDeparts(), trip.getArrives(), null)) {
                    throw new SQLException("Schedule conflict: This bus already has an overlapping non-canceled trip.");
                }
                
             
                
                String newTripno = nextTripNo(conn);
                trip.setTripno(newTripno);  
                trip.setStatusref("TS_01");
                String sql = """
                    INSERT INTO TRIPS (TRIPNO, PLATENO, ORGCODE, ORGNAME, ORGCITY,
                                       DSTCODE, DSTNAME, DSTCITY, DEPARTS, ARRIVES, FARE, TRIPSTAT)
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
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}



            /*
            SELECT b.PLATENO, b.OPNO, b.FLEETNO, b.BUSTYPE, b.CAPACITY, b.BUSSTAT, opno
            FROM BUSES b
            WHERE b.busstat = 'Active'
              AND (
                  b.bustype = 'Seated'
                  OR (
                      b.bustype = 'Sleeper'
                      AND (
                          SELECT sc.result
                          FROM SleeperChecks sc
                          WHERE sc.PLATENO = b.PLATENO
                            AND sc.CHECKDT <= ?
                          ORDER BY sc.CHECKDT DESC, sc.CHECKNO DESC
                          LIMIT 1
                      ) = 'Pass'
                  )
              )
            */

            /*
            """
            SELECT t.*
            FROM TRIPS t
            JOIN BUSES b ON t.PLATENO = b.PLATENO
            WHERE t.tripno = ?
            """
            */

