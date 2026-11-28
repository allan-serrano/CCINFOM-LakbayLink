package models;

public class Operators {
	private String opno;
	private String opname;
	private String phone;
	private String opstat;
	
	
	public Operators(String opno, String opname, String phone, String opstat) {
		this.opno = opno;
		this.opname = opname;
		this.phone = phone;
		this.opstat = opstat;
	}
	
	public String getOpno() {return opno;}
	public String getOpname() {return opname;}
	public String getPhone() {return phone;}
	public String getOpstat() throws NullPointerException {
		return opstat;
	}

	public static void displayInfoHeader() {
		System.out.printf("%-10s | %-40s | %-20s | %s-10", "opno", "operator name", "phone", "status\n");
	}

	public void displayInfo() {
		System.out.printf("%-10s | %-40s | %-20s | %s-10\n", opno, opname, phone, opstat);
	}

}
