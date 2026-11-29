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
}

