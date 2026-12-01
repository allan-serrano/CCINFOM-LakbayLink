package models;

import java.time.LocalDateTime;

public class BookingListRow {
	private Bookings booking;
	private String passname;
	private LocalDateTime departs;

	public BookingListRow(Bookings booking, String passname, LocalDateTime departs) {
		this.booking = booking;
		this.passname = passname;
		this.departs = departs;
	}

	public Bookings getBooking() {return booking;}
	public String getPassname() {return passname;}
	public LocalDateTime getDeparts() {return departs;}
}