package models;

import java.text.DecimalFormat;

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
	public Buses(String plateno, String opno, String fleetno, String bustype, int capacity, String busstat, String type, double info1, double info2) {
		this.plateno = plateno;
		this.opno = opno;
		this.fleetno = fleetno;
		this.bustype = bustype;
		this.capacity = capacity;
		this.busstat = busstat;

        if (type == "Seated") {
            this.pitchcm = info1;
		    this.recldeg = info2;
        }

        if (type == "Sleeper") {
            this.berthlen = info1;
		    this.berthwid = info2;
        }
		
	}
	
	public String getPlateno() {return plateno;}
	public String getOpno() {return opno;}
	public String getFleetno() {return fleetno;}
	public String getbustype() {return phone;}
	public String getPhone() {return phone;}
	public String getPhone() {return phone;}
	public String getEmail() throws NullPointerException {
		return email;
	}
}

