package services;
 
import dao.*;
import models.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
 
public class BookingService {
	private static Scanner scan = new Scanner(System.in);
 

	private static final String RESERVED = "Reserved";
	private static final String PAID = "Paid";
	private static final String CANCELED = "Cancelled";
	private static final String SCHEDULED = "Scheduled";
 
	// menu number n maps to the value at index n - 1
	private static final String[] BOOKING_STATUSES = {RESERVED, PAID, CANCELED};
	private static final String[] PAY_METHODS = {"Cash", "GCash", "Card"};
 
	private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final String BOOKING_FORMAT = "%5s  %-8s  %-34s  %-9s  %-16s  %4s  %-9s  %14s%n";
 

	// helpers

	private static String formatPesos(BigDecimal amount) {
		return String.format("PHP %,.2f", amount);
	}
 
	private static boolean confirm(String prompt) {
		while (true) {
			System.out.print(prompt + " [Y/N]: ");
			String input = scan.nextLine().trim().toUpperCase();
			if (input.equals("Y")) return true;
			if (input.equals("N")) return false;
			System.out.println("\n[!] Invalid input! Please try again.\n");
		}
	}
 
	private static int readChoice(int min, int max) {
		while (true) {
			System.out.print("\nChoice: ");
			try {
				int choice = Integer.parseInt(scan.nextLine().trim());
				if (choice < min || choice > max) throw new IllegalArgumentException();
				return choice;
			} catch (IllegalArgumentException e) {   // also catches NumberFormatException
				System.out.println("\n[!] Invalid input! Please try again.");
			}
		}
	}
 
	private static String readOptionalText(String prompt) {
		System.out.print(prompt);
		String input = scan.nextLine().trim();
		return input.isEmpty() ? null : input;
	}
 
	private static LocalDate readOptionalDate(String prompt, LocalDate earliest) {
		while (true) {
			System.out.print(prompt);
			String input = scan.nextLine().trim();
			if (input.isEmpty()) return null;
			try {
				LocalDate date = LocalDate.parse(input);
				if (earliest != null && date.isBefore(earliest)) {
					System.out.println("\n[!] End date cannot be earlier than start date.\n");
					continue;
				}
				return date;
			} catch (DateTimeParseException e) {
				System.out.println("\n[!] Invalid date. Please use YYYY-MM-DD.\n");
			}
		}
	}
 
	// turns a database error into a readable message (duplicate seat, passenger or receipt)
	private static String describeConflict(SQLException e) {
		String msg = e.getMessage() == null ? "" : e.getMessage();
		if (msg.contains("uq_booking_active_seat")) return "[!] That seat is already taken by another booking.";
		if (msg.contains("uq_booking_active_pass")) return "[!] This passenger already has an active booking on this trip.";
		if (msg.contains("uq_booking_receipt")) return "[!] That payment reference is already used by another booking.";
		return "[!] " + msg;
	}
 
	// a DAO update returned 0 rows: re-read the booking to find out why
	private static String explainFailedUpdate(Bookings original) throws SQLException {
		Bookings current = BookingsDAO.findByBookno(original.getBookno());
		if (current == null)
			return "[!] This booking no longer exists. It may have been deleted by someone else.";
		if (current.getVersion() != original.getVersion())
			return "[!] This booking was changed by someone else after you loaded it. Please search again to see the latest details.";
		return "[!] The change was not applied because the booking's status or the trip's departure time does not allow it.";
	}
 
	private static void displayBookingDetails(BookingListRow row) {
		Bookings b = row.getBooking();
		System.out.println("\nBooking Details\n");
		System.out.println("Booking Reference : " + b.getBookno());
		System.out.println("Passenger         : " + b.getPassno() + " - " + row.getPassname());
		System.out.println("Trip              : " + b.getTripno() + " (departs " + row.getDeparts().format(DT) + ")");
		System.out.println("Seat/Berth        : " + b.getSeatno());
		System.out.println("Status            : " + b.getBookstat());
		System.out.println("Booked At         : " + b.getBookedat().format(DT));
		System.out.println("Quoted Fare       : " + formatPesos(b.getQuotfare()));
		if (b.getPaidat() == null) {
			System.out.println("Payment           : Not yet paid");
		} else {
			System.out.println("Paid At           : " + b.getPaidat().format(DT));
			System.out.println("Payment Method    : " + b.getPaymeth());
			System.out.println("Payment Reference : " + b.getPayref());
		}
	}
 

 
	public static void bookingsMenu() throws SQLException {
		// set connections related to the module
		BookingsDAO.setConnection();
		TripsDAO.setConnection();
		BusesDAO.setConnection();
		OperatorsDAO.setConnection();
		PassengersDAO.setConnection();
		TripStatusRefDAO.setConnection();
		LocationRefDAO.setConnection();
 
		while (true) {
			System.out.println("\n============================"
							+ "\nBOOKINGS AND PAYMENT RECORDS"
							+ "\n============================"
							+ "\n\n[1] Reservation"
							+ "\n[2] Update"
							+ "\n[3] Search"
							+ "\n[4] Payment"
							+ "\n[5] Cancellation"
							+ "\n[6] Delete"
							+ "\n[7] Recorded Collection Summary"
							+ "\n[8] Go Back");
 
			int choice = readChoice(1, 8);
 
			switch (choice) {
				case 1: reservation(); break;
				case 2: updateBooking(); break;
				case 3: searchOnly(); break;
				case 4: payment(); break;
				case 5: cancellation(); break;
				case 6: delete(); break;
				case 7: CollectionReport.recordedCollectionSummary(); break;
				case 8: break;
			}
 
			if (choice == 8) break;
			if (!confirm("\nReturn to Bookings and Payment Records?")) break;
		}
	}
 
	// ------------------------------------------------------------------
	// reservation
	// ------------------------------------------------------------------
 
	// reuses Member 1's passenger search; returns null if the user gives up
	private static Passengers selectPassenger() throws SQLException {
		while (true) {
			try {
				return PassengerRecords.search();
			} catch (NullPointerException e) {
				if (!confirm(e.getMessage() + " Try again?")) return null;
			} catch (NumberFormatException | IndexOutOfBoundsException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			}
		}
	}
 
	// trips a new booking may use: Scheduled, in the future, active bus and active operator
	private static ArrayList<Trips> bookableTrips(String tripno, String scheduledNo) throws SQLException {
		ArrayList<Trips> found = TripsDAO.searchTrips(tripno, null, null, null,
				LocalDate.now(), null, scheduledNo, "Active", "Active", null);
		ArrayList<Trips> eligible = new ArrayList<>();
		LocalDateTime now = LocalDateTime.now();
		for (Trips trip : found) {
			if (trip.getDeparts().isAfter(now)) eligible.add(trip);
		}
		return eligible;
	}
 
	private static String operatorNameFor(String plateno) throws SQLException {
		ArrayList<Buses> buses = BusesDAO.getmatches(plateno, 1);
		if (buses.isEmpty()) return "N/A";
		ArrayList<Operators> operators = OperatorsDAO.getMatches(buses.get(0).getOpno(), 1);
		return operators.isEmpty() ? "N/A" : operators.get(0).getOpname();
	}
 
	// capacity of a bus, or -1 if the bus does not exist
	private static int capacityOf(String plateno) throws SQLException {
		ArrayList<Buses> buses = BusesDAO.getmatches(plateno, 1);
		return buses.isEmpty() ? -1 : buses.get(0).getCapacity();
	}
 
	// finds the terminal with this code in the list and builds "CODE - Name, City"
	private static String placeLabel(ArrayList<LocationRef> locations, String code) {
		for (LocationRef location : locations) {
			if (location.getLocationCode().equals(code)) {
				return code + " - " + location.getLocationName() + ", " + location.getLocationCity();
			}
		}
		return code + " - N/A";
	}
 
	// returns null if there is nothing to choose from or the user backs out
	private static Trips selectTrip(String scheduledNo) throws SQLException {
		ArrayList<Trips> trips = bookableTrips(null, scheduledNo);
		if (trips.isEmpty()) {
			System.out.println("\n[!] There are no scheduled upcoming trips with an active bus and operator to book.");
			return null;
		}
 
		ArrayList<LocationRef> places = LocationRefDAO.getAllLocations();
 
		System.out.println("\n==============="
						+ "\nAVAILABLE TRIPS"
						+ "\n===============\n");
		int ctr = 1;
		for (Trips trip : trips) {
			System.out.println("[" + ctr + "] " + trip.getTripno()
					+ "  |  " + operatorNameFor(trip.getPlateno())
					+ "  |  Bus " + trip.getPlateno());
			System.out.println("    " + placeLabel(places, trip.getOrgcode())
					+ "  ->  " + placeLabel(places, trip.getDstcode()));
			System.out.println("    Departs " + trip.getDeparts().format(DT)
					+ "  |  Arrives " + trip.getArrives().format(DT)
					+ "  |  Fare " + formatPesos(trip.getFare()) + "\n");
			ctr++;
		}
		System.out.println("[0] CANCEL");
 
		int choice = readChoice(0, trips.size());
		if (choice == 0) return null;
		return trips.get(choice - 1);
	}
 
	// seats 1..capacity that no Reserved or Paid booking holds on this trip
	private static ArrayList<Integer> availableSeats(String tripno, int capacity) throws SQLException {
		ArrayList<Integer> taken = BookingsDAO.getTakenSeats(tripno);
		ArrayList<Integer> free = new ArrayList<>();
		for (int seat = 1; seat <= capacity; seat++) {
			if (!taken.contains(seat)) free.add(seat);
		}
		return free;
	}
 
	private static boolean seatIsFree(String tripno, int seat, int capacity) throws SQLException {
		return seat >= 1 && seat <= capacity && !BookingsDAO.getTakenSeats(tripno).contains(seat);
	}
 
	// returns 0 when the user backs out
	private static int readSeat(ArrayList<Integer> free) {
		System.out.println("\nAvailable seat/berth numbers: " + free);
		while (true) {
			System.out.print("\nEnter seat/berth number from the list (0 to cancel): ");
			try {
				int seat = Integer.parseInt(scan.nextLine().trim());
				if (seat == 0 || free.contains(seat)) return seat;
				System.out.println("\n[!] That number is not available. Please choose from the list.");
			} catch (NumberFormatException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			}
		}
	}
 
	public static void reservation() throws SQLException {
		System.out.println("\n==========="
						+ "\nRESERVATION"
						+ "\n===========");
 
		TripStatusRef scheduled = new TripStatusRefDAO().getStatusByName(SCHEDULED);
		if (scheduled == null) {
			System.out.println("\n[!] The trip status '" + SCHEDULED + "' is not set up in the database.");
			return;
		}
		String scheduledNo = scheduled.getStatusno();
 
		// 1. passenger (existing records only)
		Passengers passenger = selectPassenger();
		if (passenger == null) return;
 
		// 2. trip
		Trips trip = selectTrip(scheduledNo);
		if (trip == null) return;
 
		if (BookingsDAO.passengerHasActiveBooking(trip.getTripno(), passenger.getPassno())) {
			System.out.println("\n[!] This passenger already has a Reserved or Paid booking on this trip.");
			return;
		}
 
		// 3. seat
		int capacity = capacityOf(trip.getPlateno());
		if (capacity < 1) {
			System.out.println("\n[!] The capacity of this trip's vehicle could not be determined.");
			return;
		}
		ArrayList<Integer> free = availableSeats(trip.getTripno(), capacity);
		if (free.isEmpty()) {
			System.out.println("\n[!] No seats are available on this trip.");
			return;
		}
		int seat = readSeat(free);
		if (seat == 0) {
			System.out.println("\n[!] Reservation aborted.");
			return;
		}
 
		// 4. review and confirm
		System.out.println("\nReservation Summary\n"
						+ "\nPassenger   : " + passenger.getPassno() + " - " + passenger.getFullname()
						+ "\nTrip        : " + trip.getTripno() + " (departs " + trip.getDeparts().format(DT) + ")"
						+ "\nSeat/Berth  : " + seat
						+ "\nQuoted Fare : " + formatPesos(trip.getFare()) + "\n");
		if (!confirm("Save this reservation?")) {
			System.out.println("\n[!] Reservation aborted.");
			return;
		}
 
		// 5. repeat every check at save time
		ArrayList<Trips> recheck = bookableTrips(trip.getTripno(), scheduledNo);
		if (recheck.isEmpty()) {
			System.out.println("\n[!] This trip is no longer available for booking.");
			return;
		}
		Trips current = recheck.get(0);
 
		if (BookingsDAO.passengerHasActiveBooking(current.getTripno(), passenger.getPassno())) {
			System.out.println("\n[!] This passenger already has a Reserved or Paid booking on this trip.");
			return;
		}
		int currentCapacity = capacityOf(current.getPlateno());
		if (!seatIsFree(current.getTripno(), seat, currentCapacity)) {
			System.out.println("\n[!] That seat is no longer available. Please start the reservation again.");
			return;
		}
		if (current.getFare().compareTo(trip.getFare()) != 0) {
			System.out.println("\n[!] The trip fare changed to " + formatPesos(current.getFare()) + " while you were booking.");
			if (!confirm("Continue with the current fare?")) {
				System.out.println("\n[!] Reservation aborted.");
				return;
			}
		}
 
		// the quoted fare is a copy of the current trip fare
		Bookings booking = new Bookings(BookingsDAO.generateBookNo(), passenger.getPassno(),
				current.getTripno(), seat, current.getFare());
		try {
			if (BookingsDAO.insert(booking) > 0)
				System.out.println("\nSuccessfully reserved! Booking reference: " + booking.getBookno());
		} catch (SQLException e) {
			System.out.println("\n" + describeConflict(e));
		}
	}
 

	// asks for the optional criteria, lists the matches and lets the user pick one
	public static BookingListRow search() throws SQLException, NullPointerException {
		System.out.println("\n======"
						+ "\nSEARCH"
						+ "\n======"
						+ "\n\nFill in any criteria. Leave a field empty to skip it.\n");
 
		String bookno = readOptionalText("Booking reference: ");
		String passKey = readOptionalText("Passenger number or name: ");
		String tripno = readOptionalText("Trip reference: ");
		LocalDate from = readOptionalDate("Departure date from (YYYY-MM-DD): ", null);
		LocalDate to = readOptionalDate("Departure date to (YYYY-MM-DD): ", from);
 
		System.out.println("\nBooking Status:");
		for (int i = 0; i < BOOKING_STATUSES.length; i++) {
			System.out.println("[" + (i + 1) + "] " + BOOKING_STATUSES[i]);
		}
		System.out.println("[0] Any");
		int statusChoice = readChoice(0, BOOKING_STATUSES.length);
		String bookstat = statusChoice == 0 ? null : BOOKING_STATUSES[statusChoice - 1];
 
		ArrayList<BookingListRow> rows = BookingsDAO.searchListing(bookno, passKey, tripno, from, to, bookstat);
		if (rows.isEmpty()) {
			throw new NullPointerException("[!] List cannot be generated as there are no records that match the inputs.");
		}
 
		System.out.println("\n======="
						+ "\nMATCHES"
						+ "\n=======\n");
		System.out.printf(BOOKING_FORMAT, "no.", "bookno", "passenger", "trip", "departure", "seat", "status", "quoted fare");
		int ctr = 1;
		for (BookingListRow row : rows) {
			Bookings b = row.getBooking();
			System.out.printf(BOOKING_FORMAT,
					"[" + ctr + "]",
					b.getBookno(),
					b.getPassno() + " " + row.getPassname(),
					b.getTripno(),
					row.getDeparts().format(DT),
					b.getSeatno(),
					b.getBookstat(),
					formatPesos(b.getQuotfare()));
			ctr++;
		}
		System.out.println("  [0]  NO MATCH");
 
		System.out.println("\nEnter the index of your correct match.");
		int index = readChoice(0, rows.size());
		if (index == 0) throw new NullPointerException("[!] No matching record was found.");
 
		BookingListRow selected = rows.get(index - 1);
		displayBookingDetails(selected);
		return selected;
	}
 
	// menu option: search and review a booking
	public static void searchOnly() throws SQLException {
		findBooking();
	}
 
	// search loop used by every feature that needs one booking; returns null if the user gives up
	private static BookingListRow findBooking() throws SQLException {
		while (true) {
			try {
				return search();
			} catch (NullPointerException e) {
				if (!confirm(e.getMessage() + " Try again?")) return null;
			}
		}
	}
 
	// ------------------------------------------------------------------
	// update (seat correction, fare correction)
	// ------------------------------------------------------------------
 
	// returns null when left empty
	private static BigDecimal readFare() {
		while (true) {
			System.out.print("\nEnter the corrected quoted fare in pesos (leave empty to cancel): ");
			String input = scan.nextLine().trim();
			if (input.isEmpty()) return null;
			try {
				BigDecimal fare = new BigDecimal(input);
				if (fare.signum() <= 0) {
					System.out.println("\n[!] Fare must be greater than zero.");
				} else if (fare.scale() > 2) {
					System.out.println("\n[!] Fare can have at most two decimal places.");
				} else if (fare.compareTo(new BigDecimal("99999999.99")) > 0) {
					System.out.println("\n[!] Fare is too large.");
				} else {
					return fare;
				}
			} catch (NumberFormatException e) {
				System.out.println("\n[!] Invalid input! Please try again.");
			}
		}
	}
 
	public static void updateBooking() throws SQLException {
		System.out.println("\n======"
						+ "\nUPDATE"
						+ "\n======");
 
		BookingListRow row = findBooking();
		if (row == null) return;
		Bookings booking = row.getBooking();
 
		if (booking.getBookstat().equals(CANCELED)) {
			System.out.println("\n[!] Cancelled bookings cannot be edited.");
			return;
		}
 
		System.out.println("\nEdit:");
		System.out.println("[1] - Seat/Berth Number"
						+ "\n[2] - Quoted Fare");
		int choice = readChoice(1, 2);
 
		if (choice == 1) editSeat(row);
		else editFare(row);
	}
 
	private static void editSeat(BookingListRow row) throws SQLException {
		Bookings booking = row.getBooking();
 
		if (!row.getDeparts().isAfter(LocalDateTime.now())) {
			System.out.println("\n[!] The seat can no longer be changed because the trip has already departed.");
			return;
		}
 
		Trips trip = TripsDAO.getTripByNo(booking.getTripno());
		if (trip == null) {
			System.out.println("\n[!] The trip of this booking could not be found.");
			return;
		}
		int capacity = capacityOf(trip.getPlateno());
		ArrayList<Integer> free = availableSeats(booking.getTripno(), capacity);
		if (free.isEmpty()) {
			System.out.println("\n[!] No other seat is available on this trip.");
			return;
		}
 
		int newSeat = readSeat(free);
		if (newSeat == 0) {
			System.out.println("\n[!] Update aborted.");
			return;
		}
		if (!confirm("Change seat " + booking.getSeatno() + " to seat " + newSeat + "?")) {
			System.out.println("\n[!] Update aborted.");
			return;
		}
 
		// repeat the availability check at save time
		if (!seatIsFree(booking.getTripno(), newSeat, capacity)) {
			System.out.println("\n[!] That seat was just taken by another booking.");
			return;
		}
 
		try {
			if (BookingsDAO.updateSeat(booking.getBookno(), newSeat, booking.getVersion()) > 0)
				System.out.println("\nSuccessfully edited!");
			else
				System.out.println("\n" + explainFailedUpdate(booking));
		} catch (SQLException e) {
			System.out.println("\n" + describeConflict(e));
		}
	}
 
	private static void editFare(BookingListRow row) throws SQLException {
		Bookings booking = row.getBooking();
 
		if (!booking.getBookstat().equals(RESERVED)) {
			System.out.println("\n[!] The quoted fare can only be corrected before payment.");
			return;
		}
 
		BigDecimal newFare = readFare();
		if (newFare == null) {
			System.out.println("\n[!] Update aborted.");
			return;
		}
		if (!confirm("Correct the quoted fare from " + formatPesos(booking.getQuotfare())
				+ " to " + formatPesos(newFare) + "?")) {
			System.out.println("\n[!] Update aborted.");
			return;
		}
 
		try {
			if (BookingsDAO.updateQuotedFare(booking.getBookno(), newFare, booking.getVersion()) > 0)
				System.out.println("\nSuccessfully edited!");
			else
				System.out.println("\n" + explainFailedUpdate(booking));
		} catch (SQLException e) {
			System.out.println("\n" + describeConflict(e));
		}
	}
 
	// ------------------------------------------------------------------
	// payment
	// ------------------------------------------------------------------
 
	public static void payment() throws SQLException {
		System.out.println("\n=============="
						+ "\nRECORD PAYMENT"
						+ "\n==============");
 
		BookingListRow row = findBooking();
		if (row == null) return;
		Bookings booking = row.getBooking();
 
		if (booking.getBookstat().equals(PAID)) {
			System.out.println("\n[!] This booking is already paid.");
			return;
		}
		if (!booking.getBookstat().equals(RESERVED)) {
			System.out.println("\n[!] Only Reserved bookings can be paid.");
			return;
		}
 
		System.out.println("\nPayment Method:");
		for (int i = 0; i < PAY_METHODS.length; i++) {
			System.out.println("[" + (i + 1) + "] " + PAY_METHODS[i]);
		}
		String paymeth = PAY_METHODS[readChoice(1, PAY_METHODS.length) - 1];
 
		String payref;
		while (true) {
			System.out.print("\nEnter the payment (receipt) reference: ");
			payref = scan.nextLine().trim();
			if (payref.isEmpty()) System.out.println("\n[!] Payment reference cannot be empty.");
			else if (payref.length() > 30) System.out.println("\n[!] Payment reference is too long (30 characters at most).");
			else break;
		}
 
		if (!confirm("Record payment of " + formatPesos(booking.getQuotfare())
				+ " by " + paymeth + " with reference " + payref + "?")) {
			System.out.println("\n[!] Payment not recorded.");
			return;
		}
 
		try {
			if (BookingsDAO.recordPayment(booking.getBookno(), paymeth, payref, booking.getVersion()) > 0)
				System.out.println("\nPayment successfully recorded! The booking is now Paid.");
			else
				System.out.println("\n" + explainFailedUpdate(booking));
		} catch (SQLException e) {
			System.out.println("\n" + describeConflict(e));
		}
	}
 
	// ------------------------------------------------------------------
	// cancellation and deletion
	// ------------------------------------------------------------------
 
	public static void cancellation() throws SQLException {
		System.out.println("\n============"
						+ "\nCANCELLATION"
						+ "\n============");
 
		BookingListRow row = findBooking();
		if (row == null) return;
		Bookings booking = row.getBooking();
 
		if (booking.getBookstat().equals(PAID)) {
			System.out.println("\n[!] Paid bookings cannot be cancelled.");
			return;
		}
		if (booking.getBookstat().equals(CANCELED)) {
			System.out.println("\n[!] This booking is already cancelled.");
			return;
		}
 
		if (!confirm("Are you sure you want to cancel this booking?")) {
			System.out.println("\n[!] Cancellation aborted.");
			return;
		}
 
		try {
			if (BookingsDAO.cancel(booking.getBookno(), booking.getVersion()) > 0)
				System.out.println("\nSuccessfully cancelled!");
			else
				System.out.println("\n" + explainFailedUpdate(booking));
		} catch (SQLException e) {
			System.out.println("\n" + describeConflict(e));
		}
	}
 
	public static void delete() throws SQLException {
		System.out.println("\n======"
						+ "\nDELETE"
						+ "\n======");
 
		BookingListRow row = findBooking();
		if (row == null) return;
		Bookings booking = row.getBooking();
 
		if (booking.getPaidat() != null) {
			System.out.println("\n[!] Paid bookings cannot be deleted.");
			return;
		}
		if (!row.getDeparts().isAfter(LocalDateTime.now())) {
			System.out.println("\n[!] Bookings can only be deleted before the trip departs.");
			return;
		}
 
		if (!confirm("Are you sure you want to delete this record?")) {
			System.out.println("\n[!] Deletion aborted.");
			return;
		}
 
		try {
			if (BookingsDAO.delete(booking.getBookno(), booking.getVersion()) > 0)
				System.out.println("\nSuccessfully deleted!");
			else
				System.out.println("\n" + explainFailedUpdate(booking));
		} catch (SQLException e) {
			System.out.println("\n" + describeConflict(e));
		}
	}
}
 