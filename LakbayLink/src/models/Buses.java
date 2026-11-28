package models;

public class Buses {
	private String plateno;
	private String opno;
	private String fleetno;
	private String bustype;
	private int capacity;
	private String busstat;

    private double pitchcm;
    private double recldeg;

    private double berthlen;
    private double berthwid;

	
	// Seated
	public Buses(String plateno, String opno, String fleetno, String bustype, int capacity, String busstat, double info1, double info2) {
		this.plateno = plateno;
		this.opno = opno;
		this.fleetno = fleetno;
		this.bustype = bustype;
		this.capacity = capacity;
		this.busstat = busstat;

        if (bustype.equals("Seated")) {
            this.pitchcm = info1;
		    this.recldeg = info2;
        }

        if (bustype.equals("Sleeper")) {
            this.berthlen = info1;
		    this.berthwid = info2;
        }
		
	}
	
	public String getPlateno() {return plateno;}
	public String getOpno() {return opno;}
	public String getFleetno() {return fleetno;}
	public String getbustype() {return bustype;}
	public int getCapacity() {return capacity;}
	public String getBusstat() {return busstat;}
	public double getPitchcm() throws NullPointerException {
		return pitchcm;
	}
    public double getRecldeg() throws NullPointerException {
		return recldeg;
	}
    public double getBerthlen() throws NullPointerException {
		return berthlen;
	}
    public double getBerthwid() throws NullPointerException {
		return berthwid;
	}

	public void displayInfoHeader() {
		System.out.printf("%-10s | %-10s | %-10s | %s-10 | %s-5 | %s-10 |%s-8|%s-8|%s-8|%s-8| \n", "plateno", "opno", "fleetno", "Type", "cap", "busstat", "pitchcm", "recldeg", "berthlen", "berthwid");
	}
	public void displayBusInfo() {
		System.out.printf("%-10s | %-10s | %-10s | %s-10 | %d-5 | %s-10 | ", plateno, opno, fleetno, bustype, capacity, busstat);
		if (this.bustype.equals("Seated") || this.bustype.equals("seated")) System.out.printf("%f-6 | %f-6 | %s-6 | %s-6 \n", pitchcm, recldeg, "NULL", "NULL");
		if (this.bustype.equals("Sleeper") || this.bustype.equals("sleeper")) System.out.printf("%s-6 | %s-6 | %f-6 | %f-6 \n", "NULL", "NULL", berthlen, berthwid);
	}

	public void setPlateno(String plateno) {this.plateno = plateno;}
	public void setOpno(String opno) {this.opno = opno;}
	public void setFleetno(String fleetno) {this.fleetno = fleetno;}
	public void setbustype(String bustype) {this.bustype = bustype;}
	public void setCapacity(int capacity) {this.capacity = capacity;}
	public void setBusstat(String busstat) {this.busstat = busstat;}
	public void setPitchcm(double pitchcm) throws NullPointerException {
		this.pitchcm = pitchcm;
	}
    public void setRecldeg(double recldeg) throws NullPointerException {
		this.recldeg = recldeg;
	}
    public void setBerthlen(double berthlen) throws NullPointerException {
		this.berthlen = berthlen;
	}
    public void setBerthwid(double berthwid) throws NullPointerException {
		this.berthwid = berthwid;
	}
}

