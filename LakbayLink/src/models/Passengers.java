package models;

public class Passengers {
	private String passno;
	private String fullname;
	private String phone;
	private String email;
	private int bookingcount;
	
	public Passengers(String passno, String fullname, int bookingcount, String phone, String email) {
		this.passno = passno;
		this.fullname = fullname;
		this.bookingcount = bookingcount;
		this.phone = phone;
		this.email = email;
	}
	
	public Passengers(String passno, String fullname, String phone) {
		this.passno = passno;
		this.fullname = fullname;
		this.phone = phone;
	}
	
	public Passengers(String passno, String fullname, String phone, String email) {
		this.passno = passno;
		this.fullname = fullname;
		this.phone = phone;
		this.email = email;
	}
	
	public void changeFullname(String fullname) {this.fullname = fullname;}
	
	public String getPassno() {return passno;}
	public String getFullname() {return fullname;}
	public String getPhone() {return phone;}
	public String getEmail() throws NullPointerException {
		return email;
	}
	public int getBookingCount() throws NullPointerException {
		return bookingcount;
	}
}
