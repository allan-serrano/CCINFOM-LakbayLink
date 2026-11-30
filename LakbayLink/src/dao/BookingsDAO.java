package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;
import models.Bookings;
import models.BookingListRow;
import models.CollectionSummary;

public class BookingsDAO {
	private static Connection connection = null;

	public static void setConnection() throws SQLException {
		connection = DBConnection.getConnection();
	}


	private static final String SELECT_COLS =
		"b.bookno, b.passno, b.tripno, b.seatno, b.bookedat, b.bookstat, "
		+ "b.quotfare, b.paidat, b.paymeth, b.payref, b.bookversion";

	private static Bookings mapRow(ResultSet r) throws SQLException {
		return new Bookings(
			r.getString("bookno"),
			r.getString("passno"),
			r.getString("tripno"),
			r.getInt("seatno"),
			r.getObject("bookedat", LocalDateTime.class),
			r.getString("bookstat"),
			r.getBigDecimal("quotfare"),
			r.getObject("paidat", LocalDateTime.class),   // null if unpaid
			r.getString("paymeth"),
			r.getString("payref"),
			r.getInt("bookversion"));
	}

	// nextno = highest existing number + 1 (safe after deletions)
	public static String generateBookNo() throws SQLException {
		String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(bookno, 3) AS UNSIGNED)), 0) + 1 AS nextno "
				   + "FROM bookings";
		try (PreparedStatement ps = connection.prepareStatement(sql);
			 ResultSet r = ps.executeQuery()) {
			r.next();
			return "BK" + String.format("%06d", r.getInt("nextno"));
		}
	}

	public static int insert(Bookings b) throws SQLException {
		String sql = "INSERT INTO bookings (bookno, passno, tripno, seatno, quotfare) "
				   + "VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, b.getBookno());
			ps.setString(2, b.getPassno());
			ps.setString(3, b.getTripno());
			ps.setInt(4, b.getSeatno());
			ps.setBigDecimal(5, b.getQuotfare());
			return ps.executeUpdate();
		}
	}

	public static Bookings findByBookno(String bookno) throws SQLException {
		String sql = "SELECT " + SELECT_COLS + " FROM bookings b WHERE b.bookno = ?";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, bookno);
			try (ResultSet r = ps.executeQuery()) {
				return r.next() ? mapRow(r) : null;
			}
		}
	}

	// For the report.
	// pass null for no restriction in opno, paymeth and minimum.
	public static ArrayList<CollectionSummary> retrieveReport4(LocalDate start, LocalDate end,
			String opno, String paymeth, BigDecimal minimum) throws SQLException {
 
		StringBuilder sql = new StringBuilder(
			"SELECT o.opname, b.paymeth, COUNT(b.bookno) AS paid_count, SUM(b.quotfare) AS total "
			+ "FROM bookings b "
			+ "JOIN trips t ON t.tripno = b.tripno "
			+ "JOIN buses bu ON bu.plateno = t.plateno "
			+ "JOIN operators o ON o.opno = bu.opno "
			+ "WHERE b.bookstat = 'Paid' AND b.paidat >= ? AND b.paidat < ? ");
		List<Object> params = new ArrayList<>();
		params.add(start.atStartOfDay());
		params.add(end.plusDays(1).atStartOfDay());   // whole end date counts
 
		if (opno != null) { sql.append("AND o.opno = ? "); params.add(opno); }
		if (paymeth != null) { sql.append("AND b.paymeth = ? "); params.add(paymeth); }
 
		sql.append("GROUP BY o.opno, o.opname, b.paymeth ");
		if (minimum != null) { sql.append("HAVING SUM(b.quotfare) >= ? "); params.add(minimum); }
 
		// CAST: an ENUM column sorts by its declared order (Cash, GCash, Card), not alphabetically
		sql.append("ORDER BY total DESC, o.opname ASC, CAST(b.paymeth AS CHAR) ASC");
 
		ArrayList<CollectionSummary> rows = new ArrayList<>();
		try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
			try (ResultSet r = ps.executeQuery()) {
				while (r.next()) {
					rows.add(new CollectionSummary(
						r.getString("opname"),
						r.getString("paymeth"),
						r.getInt("paid_count"),
						r.getBigDecimal("total")));
				}
			}
		}
		return rows;
	}

	public static ArrayList<Bookings> search(String bookno, String passKey, String tripno,
			LocalDate departFrom, LocalDate departTo, String bookstat) throws SQLException {

		StringBuilder sql = new StringBuilder(
			"SELECT " + SELECT_COLS + " FROM bookings b "
			+ "JOIN passengers p ON p.passno = b.passno "
			+ "JOIN trips t ON t.tripno = b.tripno WHERE 1 = 1");
		List<Object> params = new ArrayList<>();

		if (bookno != null) { sql.append(" AND b.bookno = ?"); params.add(bookno); }
		if (passKey != null) {
			sql.append(" AND (b.passno = ? OR p.fullname LIKE ?)");
			params.add(passKey);
			params.add("%" + passKey + "%");
		}
		if (tripno != null) { sql.append(" AND b.tripno = ?"); params.add(tripno); }
		if (departFrom != null) {
			sql.append(" AND t.departs >= ?");
			params.add(departFrom.atStartOfDay());
		}
		if (departTo != null) {   
			sql.append(" AND t.departs < ?");
			params.add(departTo.plusDays(1).atStartOfDay());
		}
		if (bookstat != null) { sql.append(" AND b.bookstat = ?"); params.add(bookstat); }

		sql.append(" ORDER BY b.bookedat DESC, b.bookno ASC");

		ArrayList<Bookings> results = new ArrayList<>();
		try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
			try (ResultSet r = ps.executeQuery()) {
				while (r.next()) results.add(mapRow(r));
			}
		}
		return results;
	}

//    Same filters as search(), but added the passenger name and the
//    trip's scheduled departure
//    All parameters are optional. pass null for no restriction.
 
	public static ArrayList<BookingListRow> searchListing(String bookno, String passKey, String tripno,
			LocalDate departFrom, LocalDate departTo, String bookstat) throws SQLException {
 
		StringBuilder sql = new StringBuilder(
			"SELECT " + SELECT_COLS + ", p.fullname, t.departs FROM bookings b "
			+ "JOIN passengers p ON p.passno = b.passno "
			+ "JOIN trips t ON t.tripno = b.tripno WHERE 1 = 1");
		List<Object> params = new ArrayList<>();
 
		if (bookno != null) { sql.append(" AND b.bookno = ?"); params.add(bookno); }
		if (passKey != null) {
			sql.append(" AND (b.passno = ? OR p.fullname LIKE ?)");
			params.add(passKey);
			params.add("%" + passKey + "%");
		}
		if (tripno != null) { sql.append(" AND b.tripno = ?"); params.add(tripno); }
		if (departFrom != null) {
			sql.append(" AND t.departs >= ?");
			params.add(departFrom.atStartOfDay());
		}
		if (departTo != null) {
			sql.append(" AND t.departs < ?");
			params.add(departTo.plusDays(1).atStartOfDay());
		}
		if (bookstat != null) { sql.append(" AND b.bookstat = ?"); params.add(bookstat); }
 
		sql.append(" ORDER BY b.bookedat DESC, b.bookno ASC");
 
		ArrayList<BookingListRow> rows = new ArrayList<>();
		try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
			try (ResultSet r = ps.executeQuery()) {
				while (r.next()) {
					rows.add(new BookingListRow(
						mapRow(r),
						r.getString("fullname"),
						r.getObject("departs", LocalDateTime.class)));
				}
			}
		}
		return rows;
	}

	public static ArrayList<Integer> getTakenSeats(String tripno) throws SQLException {
		String sql = "SELECT seatno FROM bookings "
				   + "WHERE tripno = ? AND bookstat IN ('Reserved','Paid') ORDER BY seatno";
		ArrayList<Integer> seats = new ArrayList<>();
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, tripno);
			try (ResultSet r = ps.executeQuery()) {
				while (r.next()) seats.add(r.getInt("seatno"));
			}
		}
		return seats;
	}

	public static boolean passengerHasActiveBooking(String tripno, String passno) throws SQLException {
		String sql = "SELECT 1 FROM bookings "
				   + "WHERE tripno = ? AND passno = ? AND bookstat IN ('Reserved','Paid') LIMIT 1";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, tripno);
			ps.setString(2, passno);
			try (ResultSet r = ps.executeQuery()) {
				return r.next();
			}
		}
	}

	
	public static int countActiveByTrip(String tripno) throws SQLException {
		String sql = "SELECT COUNT(*) AS total FROM bookings "
				   + "WHERE tripno = ? AND bookstat IN ('Reserved','Paid')";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, tripno);
			try (ResultSet r = ps.executeQuery()) {
				r.next();
				return r.getInt("total");
			}
		}
	}


	public static int updateSeat(String bookno, int newSeat, int expectedVersion) throws SQLException {
		String sql = "UPDATE bookings b JOIN trips t ON t.tripno = b.tripno "
				   + "SET b.seatno = ?, b.bookversion = b.bookversion + 1 "
				   + "WHERE b.bookno = ? AND b.bookversion = ? "
				   + "AND b.bookstat IN ('Reserved','Paid') AND t.departs > NOW()";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setInt(1, newSeat);
			ps.setString(2, bookno);
			ps.setInt(3, expectedVersion);
			return ps.executeUpdate();
		}
	}

	
	public static int updateQuotedFare(String bookno, BigDecimal newFare, int expectedVersion) throws SQLException {
		String sql = "UPDATE bookings SET quotfare = ?, bookversion = bookversion + 1 "
				   + "WHERE bookno = ? AND bookversion = ? AND bookstat = 'Reserved'";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setBigDecimal(1, newFare);
			ps.setString(2, bookno);
			ps.setInt(3, expectedVersion);
			return ps.executeUpdate();
		}
	}

	
	public static int recordPayment(String bookno, String paymeth, String payref, int expectedVersion) throws SQLException {
		String sql = "UPDATE bookings SET bookstat = 'Paid', paidat = NOW(), paymeth = ?, payref = ?, "
				   + "bookversion = bookversion + 1 "
				   + "WHERE bookno = ? AND bookversion = ? AND bookstat = 'Reserved'";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, paymeth);
			ps.setString(2, payref);
			ps.setString(3, bookno);
			ps.setInt(4, expectedVersion);
			return ps.executeUpdate();
		}
	}

	public static int cancel(String bookno, int expectedVersion) throws SQLException {
		String sql = "UPDATE bookings SET bookstat = 'Cancelled', bookversion = bookversion + 1 "
				   + "WHERE bookno = ? AND bookversion = ? AND bookstat = 'Reserved'";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, bookno);
			ps.setInt(2, expectedVersion);
			return ps.executeUpdate();
		}
	}


	public static int delete(String bookno, int expectedVersion) throws SQLException {
		String sql = "DELETE b FROM bookings b JOIN trips t ON t.tripno = b.tripno "
				   + "WHERE b.bookno = ? AND b.bookversion = ? "
				   + "AND b.paidat IS NULL AND t.departs > NOW()";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, bookno);
			ps.setInt(2, expectedVersion);
			return ps.executeUpdate();
		}
	}
}