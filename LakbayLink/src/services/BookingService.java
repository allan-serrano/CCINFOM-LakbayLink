package services;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

import dao.BookingsDAO;
import models.Bookings;

public class BookingService {
	private static Scanner scan = new Scanner(System.in);

	private static final String RESERVED = "Reserved";
	private static final String PAID = "Paid";
	private static final String CANCELLED = "Cancelled";   // matches the SQL script
	private static final String[] STATUSES = {RESERVED, PAID, CANCELLED};
	private static final String[] METHODS = {"Cash", "GCash", "Card"};
	private static final int PAYREF_MAX = 30;

    
	public static void bookingMenu() throws SQLException {
		BookingsDAO.setConnection();

		while (true) {
			System.out.println("\n========Booking Records========"
					+ "\n\n[1] Search"
					+ "\n[2] Correct Quoted Fare"
					+ "\n[3] Record Payment"
					+ "\n[4] Cancel Reservation"
					+ "\n[5] Delete Reservation"
					+ "\n[6] Go Back");

			int choice = readInt("\nChoice (enter a number): ", 1, 7);
			if (choice == 6) break;

			try {
				switch (choice) {
					case 1: searchBookings(); break;
					case 2: correctFare(); break;
					case 3: recordPayment(); break;
					case 4: cancelBooking(); break;
					case 5: deleteBooking(); break;
				}
			} catch (SQLException e) {
				System.out.println("\n[!] Database error (" + e.getErrorCode() + "): " + e.getMessage());
			}
		}
	}


	public static void searchBookings() throws SQLException {
		System.out.println("\n========SEARCH BOOKINGS========");
		Bookings b = selectBooking();
		if (b == null) return;
		displayDetail(b);
	}

	// ================= QUOTED FARE CORRECTION =================

	public static void correctFare() throws SQLException {
		System.out.println("\n========CORRECT QUOTED FARE========");
		Bookings b = selectBooking();
		if (b == null) return;
		displayDetail(b);

		if (!b.getBookstat().equals(RESERVED)) {
			System.out.println("[!] Only unpaid (Reserved) bookings can have their quoted fare corrected.");
			return;
		}
		BigDecimal newFare = readFare("New quoted fare in pesos: ");
		if (!confirm("Change quoted fare from " + peso(b.getQuotfare()) + " to " + peso(newFare)
				+ "? This is a fare correction.")) {
			System.out.println("No changes saved.");
			return;
		}
		int rows = BookingsDAO.updateQuotedFare(b.getBookno(), newFare, b.getVersion());
		if (rows > 0) System.out.println("Quoted fare updated!");
		else explainFailure(b.getBookno(), b.getVersion(), "only Reserved bookings can be corrected.");
	}

	public static void recordPayment() throws SQLException {
		System.out.println("\n========RECORD PAYMENT========");
		Bookings b = selectBooking();
		if (b == null) return;
		displayDetail(b);

		if (!b.getBookstat().equals(RESERVED)) {
			System.out.println("[!] Only unpaid Reserved bookings can be paid (this one is " + b.getBookstat() + ").");
			return;
		}

		String method = chooseFrom("Payment method:", METHODS);
		String payref;
		while (true) {
			payref = readOptional("Receipt reference (max " + PAYREF_MAX + " characters): ");
			if (payref != null && payref.length() <= PAYREF_MAX) break;
			System.out.println("[!] A receipt reference of 1-" + PAYREF_MAX + " characters is required.");
		}

		if (!confirm("Record " + method + " payment of " + peso(b.getQuotfare()) + " (ref " + payref + ")?")) {
			System.out.println("Payment not recorded.");
			return;
		}
		try {
			int rows = BookingsDAO.recordPayment(b.getBookno(), method, payref, b.getVersion());
			if (rows > 0) System.out.println("Payment recorded. Booking is now Paid.");
			else explainFailure(b.getBookno(), b.getVersion(), "only Reserved bookings can be paid.");
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062) System.out.println("[!] That receipt reference is already used by another booking.");
			else throw e;
		}
	}

	public static void cancelBooking() throws SQLException {
		System.out.println("\n========CANCEL RESERVATION========");
		Bookings b = selectBooking();
		if (b == null) return;
		displayDetail(b);

		if (b.getBookstat().equals(PAID)) {
			System.out.println("[!] Paid bookings cannot be cancelled here (refunds are out of scope).");
			return;
		}
		if (!b.getBookstat().equals(RESERVED)) {
			System.out.println("[!] This booking is already " + b.getBookstat() + ".");
			return;
		}
		if (!confirm("Cancel booking " + b.getBookno() + "? The seat will be released.")) {
			System.out.println("Not cancelled.");
			return;
		}
		int rows = BookingsDAO.cancel(b.getBookno(), b.getVersion());
		if (rows > 0) System.out.println("Booking cancelled.");
		else explainFailure(b.getBookno(), b.getVersion(), "only Reserved bookings can be cancelled.");
	}

	public static void deleteBooking() throws SQLException {
		System.out.println("\n========DELETE RESERVATION========");
		Bookings b = selectBooking();
		if (b == null) return;
		displayDetail(b);

		if (b.getBookstat().equals(PAID)) {
			System.out.println("[!] Paid bookings cannot be deleted here (refunds are out of scope).");
			return;
		}
		System.out.println("Note: cancelling is preferred if the record should be kept.");
		if (!confirm("Permanently delete booking " + b.getBookno() + "?")) {
			System.out.println("Not deleted.");
			return;
		}
		// the DAO only deletes unpaid bookings on trips that have not departed
		int rows = BookingsDAO.delete(b.getBookno(), b.getVersion());
		if (rows > 0) System.out.println("Booking deleted.");
		else explainFailure(b.getBookno(), b.getVersion(),
				"only unpaid bookings can be deleted, and only before the trip departs.");
	}



	
	// returns a freshly loaded booking (current version) or null
	private static Bookings selectBooking() throws SQLException {
		System.out.println("Press Enter to skip any criterion.");
		String bookno = readOptional("Booking reference: ");
		String passKey = readOptional("Passenger number or name: ");
		String tripno = readOptional("Trip reference: ");

		LocalDate from, to;
		while (true) {
			from = readOptionalDate("Departure date from (YYYY-MM-DD): ");
			to = readOptionalDate("Departure date to   (YYYY-MM-DD): ");
			if (from != null && to != null && from.isAfter(to)) {
				System.out.println("[!] The start date must not be after the end date.");
				continue;
			}
			break;
		}

		System.out.println("Booking status:\n[0] Any");
		for (int i = 0; i < STATUSES.length; i++) System.out.println("[" + (i + 1) + "] " + STATUSES[i]);
		int s = readInt("Choice (enter a number): ", 0, STATUSES.length);
		String status = (s == 0) ? null : STATUSES[s - 1];

		ArrayList<Bookings> matches = BookingsDAO.search(bookno, passKey, tripno, from, to, status);
		if (matches.isEmpty()) {
			System.out.println("[!] No matching bookings found.");
			return null;
		}

		System.out.println("\n[0] NONE OF THESE");
		for (int i = 0; i < matches.size(); i++) {
			System.out.println("[" + (i + 1) + "] " + line(matches.get(i)));
		}
		int idx = readInt("\nEnter the number of the correct booking: ", 0, matches.size());
		if (idx == 0) return null;

		Bookings fresh = BookingsDAO.findByBookno(matches.get(idx - 1).getBookno());
		if (fresh == null) System.out.println("[!] That booking no longer exists.");
		return fresh;
	}

	

	private static String line(Bookings b) {
		return "Booking: " + b.getBookno() + ", Passenger: " + b.getPassno()
				+ ", Trip: " + b.getTripno() + ", Seat: " + b.getSeatno()
				+ ", Status: " + b.getBookstat() + ", Quoted fare: " + peso(b.getQuotfare());
	}

	private static void displayDetail(Bookings b) {
		System.out.println(line(b));
		System.out.println("   Booked at: " + b.getBookedat());
		if (b.getPaidat() != null) {
			System.out.println("   Payment: " + b.getPaymeth() + ", receipt " + b.getPayref()
					+ ", paid at " + b.getPaidat());
		} else {
			System.out.println("   Payment: none recorded");
		}
	}

	// called when an UPDATE/DELETE changed 0 rows
	private static void explainFailure(String bookno, int expectedVersion, String rule) throws SQLException {
		Bookings now = BookingsDAO.findByBookno(bookno);
		if (now == null) {
			System.out.println("[!] This booking no longer exists.");
		} else if (now.getVersion() != expectedVersion) {
			System.out.println("[!] This booking was changed by someone else after you loaded it. "
					+ "Nothing was saved; search again to see the latest values.");
		} else {
			System.out.println("[!] Not allowed: " + rule);
		}
	}

	private static String peso(BigDecimal amount) {
		return String.format("PHP %,.2f", amount);
	}

	
    //input helpers
	private static int readInt(String prompt, int min, int max) {
		while (true) {
			System.out.print(prompt);
			try {
				int v = Integer.parseInt(scan.nextLine().trim());
				if (v < min || v > max) throw new NumberFormatException();
				return v;
			} catch (NumberFormatException e) {
				System.out.println("Invalid input! Enter a number from " + min + " to " + max + ".");
			}
		}
	}

	private static boolean confirm(String prompt) {
		while (true) {
			System.out.print(prompt + " [Y/N]: ");
			String s = scan.nextLine().trim().toUpperCase();
			if (s.equals("Y")) return true;
			if (s.equals("N")) return false;
			System.out.println("Invalid input! Please try again.");
		}
	}

	private static String readOptional(String prompt) {
		System.out.print(prompt);
		String s = scan.nextLine().trim();
		return s.isEmpty() ? null : s;
	}

	private static LocalDate readOptionalDate(String prompt) {
		while (true) {
			String s = readOptional(prompt);
			if (s == null) return null;
			try {
				return LocalDate.parse(s);
			} catch (DateTimeParseException e) {
				System.out.println("[!] Use the format YYYY-MM-DD.");
			}
		}
	}

	private static LocalDate readRequiredDate(String prompt) {
		while (true) {
			LocalDate d = readOptionalDate(prompt);
			if (d != null) return d;
			System.out.println("[!] A date is required.");
		}
	}

	private static BigDecimal readFare(String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				BigDecimal v = new BigDecimal(scan.nextLine().trim());
				if (v.signum() <= 0 || v.scale() > 2 || v.precision() - v.scale() > 8) throw new NumberFormatException();
				return v;
			} catch (NumberFormatException e) {
				System.out.println("[!] Enter a positive amount with at most 2 decimals.");
			}
		}
	}

	// blank = null (no minimum); 0 or more, at most 2 decimals
	private static BigDecimal readOptionalAmount(String prompt) {
		while (true) {
			String s = readOptional(prompt);
			if (s == null) return null;
			try {
				BigDecimal v = new BigDecimal(s);
				if (v.signum() < 0 || v.scale() > 2) throw new NumberFormatException();
				return v;
			} catch (NumberFormatException e) {
				System.out.println("[!] Enter an amount of 0 or more with at most 2 decimals, or leave blank.");
			}
		}
	}

	// menu numbers map to the real values
	private static String chooseFrom(String title, String[] values) {
		System.out.println(title);
		for (int i = 0; i < values.length; i++) System.out.println("[" + (i + 1) + "] " + values[i]);
		return values[readInt("Choice (enter a number): ", 1, values.length) - 1];
	}
}