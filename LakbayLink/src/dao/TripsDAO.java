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
        rs.getString("statno"));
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
            WHERE tripno LIKE 'TRP-%';
            """;
        try(PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            
            //Checks if there is a previous record(if the current record is not the first)
            int n = 1;
            if(rs.next()){
                n = rs.getInt("recent") + 1;
            }
            return String.format("TRP-%05d", n);
        }
    }
    
    public static Trips getTripByNo(String tripNo) throws SQLException {
        String sql =
                """
                SELECT *
                FROM trips
                WHERE tripno = ?;
                """;
        try(PreparedStatement ps = connection.prepareStatement(sql)){
        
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
    public static boolean createTrip(String plateno, String orgcode, String dstcode,
                                     LocalDateTime departs, LocalDateTime arrives,
                                     BigDecimal fare, String statusno) throws SQLException {
        String sql = """
                INSERT INTO trips (tripno, plateno, orgcode,
                                   dstcode, departs, arrives, fare, tripstatno)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nextTripNo());
            ps.setString(2, plateno);
            ps.setString(3, orgcode);
            ps.setString(4, dstcode);
            ps.setObject(5, departs);
            ps.setObject(6, arrives);
            ps.setBigDecimal(7, fare);
            ps.setString(8, statusno);

            return ps.executeUpdate() > 0;
        }
    }
    
    //Find similar trips
  public static ArrayList<Trips> searchTrips(String tripNo, String opno, String orgCode,
            String dstCode, LocalDate startDate, LocalDate endDate, String statNo, String busstat, String opstat) throws SQLException {

        StringBuilder sql = new StringBuilder(
            "SELECT t.tripno, t.plateno, t.orgcode, t.dstcode, t.departs, t.arrives, t.fare, t.tripstatno "
            + "FROM trips t "
            + "JOIN buses b ON t.plateno = b.plateno "
            + "JOIN operators o ON b.opno = o.opno "
            + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (tripNo != null) {
            sql.append("AND t.tripno = ? ");
            params.add(tripNo);
        }
        if (opno != null) {
            sql.append("AND o.opno = ? ");
            params.add(opno);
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
            sql.append("AND o.opstat = ? ");
            params.add(opstat);
        }
        sql.append("ORDER BY t.departs ASC, t.tripno ASC");

        ArrayList<Trips> results = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(processTrip(rs));
                }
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
            LocalDateTime arrives, String excludeTripNo) throws SQLException {
        String sql = """
                SELECT COUNT(*) 
                FROM trips t
                JOIN trip_status_ref tsr ON t.tripstatno = tsr.statusno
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
    
    
    /*
Generate a report listing non-canceled trips departing within a selected period, showing the trip reference,
operator, scheduled departure, origin and destination terminals, vehicle capacity, occupied seats, remaining
seats, and occupancy percentage. Each row represents one trip. 
Include trips with no active bookings and
display zero occupied seats, the full remaining capacity, and zero occupancy percentage.
    
Users select inclusive start and end dates for scheduled departures. 
    
Optional filters include operator, origin, terminal code, destination terminal code, and the statuses "Scheduled", "Departed", "Completed", or “All non-canceled”. All means no restriction for the corresponding selection. 
    "Canceled" trips are always excluded.
"Reserved" and "Paid" bookings occupy seats; "Canceled" bookings do not. Count each active booking once.
Remaining seats equal capacity minus the number of occupied seats. Occupancy percentage equals the
number of occupied seats divided by capacity, multiplied by 100. Capacity must be positive, and active seat
reservations must not exceed it. Invalid capacity or overbooking must be corrected rather than disguised in the
report.
An optional minimum occupied-seat count restricts displayed trips. An empty threshold applies no additional
minimum; zero retains trips with no active bookings. Arrange results by scheduled departure and trip
reference. This report does not compare trips against operator averages and does not include payment totals.
        
    
    */
    public static ArrayList<Object[]> generateOccupancyReport(
            LocalDate startDate,
            LocalDate endDate,
            String opno,
            String orgCode,
            String dstCode,
            String statusName,
            Integer minOccupied
    ) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT t.tripno,
                       o.opname,
                       t.departs,
                       t.orgcode,
                       lo.locationname AS orgname,
                       t.dstcode,
                       ld.locationname AS dstname,
                       b.capacity,
                       COUNT(bk.bookno) AS occupied,
                       (b.capacity - COUNT(bk.bookno)) AS remaining,
                       ROUND((COUNT(bk.bookno) * 100.0) / b.capacity, 2) AS occupancy_pct
                FROM trips t
                JOIN buses b ON t.plateno = b.plateno
                JOIN operators o ON b.opno = o.opno
                JOIN location_ref lo ON t.orgcode = lo.locationcode
                JOIN location_ref ld ON t.dstcode = ld.locationcode
                JOIN trip_status_ref tsr ON t.tripstatno = tsr.statusno
                LEFT JOIN bookings bk ON bk.tripno = t.tripno AND bk.bookstat IN ('Reserved', 'Paid')
                WHERE t.departs >= ?
                  AND t.departs < ?
                  AND tsr.statusname <> 'Canceled'
                """);

        List<Object> params = new ArrayList<>();
        params.add(Timestamp.valueOf(startDate.atStartOfDay()));
        params.add(Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));

        if (opno != null) {
            sql.append(" AND o.opno = ?");
            params.add(opno);
        }
        if (orgCode != null) {
            sql.append(" AND t.orgcode = ?");
            params.add(orgCode);
        }
        if (dstCode != null) {
            sql.append(" AND t.dstcode = ?");
            params.add(dstCode);
        }
        if (statusName != null) {
            sql.append(" AND tsr.statusname = ?");
            params.add(statusName);
        }

        sql.append("""
                 GROUP BY t.tripno, o.opname, t.departs,
                          t.orgcode, lo.locationname, t.dstcode, ld.locationname,
                          b.capacity
                 HAVING b.capacity > 0 AND COUNT(bk.bookno) <= b.capacity
                """);

        if (minOccupied != null) {
            sql.append(" AND COUNT(bk.bookno) >= ?");
            params.add(minOccupied);
        }

        sql.append(" ORDER BY t.departs ASC, t.tripno ASC");

        ArrayList<Object[]> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{
                        rs.getString("tripno"),
                        rs.getString("opname"),
                        rs.getObject("departs", LocalDateTime.class),
                        rs.getString("orgcode"),
                        rs.getString("orgname"),
                        rs.getString("dstcode"),
                        rs.getString("dstname"),
                        rs.getInt("capacity"),
                        rs.getInt("occupied"),
                        rs.getInt("remaining"),
                        rs.getDouble("occupancy_pct")
                    });
                }
            }
        }
        return results;
    }
}

    
   
