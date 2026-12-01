package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Bookings {
	private String bookno;
	private String passno;
	private String tripno;
	private int seatno;
	private LocalDateTime bookedat;
	private String bookstat;
    //used bigdecimal isntead of  double
    //helpful in storing the exact value of peso
    //so it matches with the quotfare DECIMAL(10,2) field
	private BigDecimal quotfare;
	private LocalDateTime paidat;   // null while unpaid
	private String paymeth;         // null while unpaid
	private String payref;          // null while unpaid
	private int bookversion;

	// for a new reservation: bookedat and bookstat come from the DB defaults
	public Bookings(String bookno, String passno, String tripno,
					int seatno, BigDecimal quotfare) {
		this.bookno = bookno;
		this.passno = passno;
		this.tripno = tripno;
		this.seatno = seatno;
		this.quotfare = quotfare;
	}

	// for a row loaded from the database
	public Bookings(String bookno, String passno, String tripno, int seatno,
					LocalDateTime bookedat, String bookstat, BigDecimal quotfare,
					LocalDateTime paidat, String paymeth, String payref, int bookversion) {
		this(bookno, passno, tripno, seatno, quotfare);
		this.bookedat = bookedat;
		this.bookstat = bookstat;
		this.paidat = paidat;
		this.paymeth = paymeth;
		this.payref = payref;
		this.bookversion = bookversion;
	}

	public String getBookno() {return bookno;}
	public String getPassno() {return passno;}
	public String getTripno() {return tripno;}
	public int getSeatno() {return seatno;}
	public LocalDateTime getBookedat() {return bookedat;}
	public String getBookstat() {return bookstat;}
	public BigDecimal getQuotfare() {return quotfare;}
	public LocalDateTime getPaidat() {return paidat;}
	public String getPaymeth() {return paymeth;}
	public String getPayref() {return payref;}
	public int getVersion() {return bookversion;}
	public void setVersion(int bookversion) {this.bookversion = bookversion;}
}