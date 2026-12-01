package models;

public class Buses {
	private String plateno;
	private String opno;
	private String operatorname;
	private String fleetno;
	private String bustype;
	private int capacity;
	private String busstat;
	private int assignments;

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

	public Buses(String plateno, String opno, String fleetno, String bustype, int capacity, String busstat) {
		this.plateno = plateno;
		this.opno = opno;
		this.fleetno = fleetno;
		this.bustype = bustype;
		this.capacity = capacity;
		this.busstat = busstat;
	}

	public Buses(String plateno, String opno, String bustype, int capacity, int assignments) {
		this.plateno = plateno;
		this.operatorname = opno;
		this.bustype = bustype;
		this.capacity = capacity;
		this.assignments = assignments;
		
	}
	
	public String getPlateno() throws NullPointerException {return plateno;}
	public String getOpno() throws NullPointerException {return opno;}
	public String getFleetno() throws NullPointerException {return fleetno;}
	public String getbustype() throws NullPointerException {return bustype;}
	public int getCapacity() throws NullPointerException {return capacity;}
	public String getBusstat() throws NullPointerException {return busstat;}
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

	public static void displayInfoHeader(String type) {
		System.out.printf("%-10s | %-10s | %-10s | %-10s | %-5s | %-12s ", "Plateno", "Opno", "Fleetno", "Type", "cap", "busstat");
		if (type.toLowerCase().equals("seated")) System.out.printf("|%-8s|%-8s \n","pitchcm", "recldeg");
		if (type.toLowerCase().equals("sleeper")) System.out.printf("|%-8s|%-8s \n","berthlen", "berthwid");
	}
	public static void displayInfoHeader(int type) {
		System.out.printf("%-10s | %-10s | %-10s | %-10s | %-5s | %-12s ", "Plateno", "Opno", "Fleetno", "Type", "Cap", "busstat");
		if (type == 1) System.out.printf("| %-8s| %-8s \n","pitchcm", "recldeg");
		if (type == 2) System.out.printf("| %-8s|%-8s \n","berthlen", "berthwid");
	}

	public static void displaySimplifiedHeader() {
		System.out.printf("[SEL] %-10s | %-30s | %-10s \n", "plateno", "operator", "fleetno");
	}

	public static void displayReportHeader() {
		System.out.printf("[NUM] %-10s | %-30s | %-10s |%-8s| %s \n", "Plateno", "Operator", "Category", "Capacity", "Assignments");
	}

	public static void previewBusInfo(String plateno, String opno, String fleetno, int bustype, int capacity, int busstat, double info1, double info2) {
		String status, type;
		switch(bustype) { // 1 = Seated, 2 = Sleeper
			default: case 1: type = "Seated"; break;
			case 2: type = "Sleeper"; break;
		}
		switch(busstat) { // 1 = Active, 2 = Maintenance, 3 = Retired
			default: case 1: status = "Active"; break;
			case 2: status = "Maintenance"; break;
			case 3: status = "Retired"; break;
		}
		System.out.printf("%-10s | %-10s | %-10s | %-10s | %-5d | %-12s | ", plateno, opno, fleetno, type, capacity, status);
		if (bustype == 1) System.out.printf("%-7.2f | %-7.2f \n", info1, info2);
		if (bustype == 2) System.out.printf("%-7.2f | f-7.2f \n", info1, info2);
	}

	public void displayBusInfo() {
		System.out.printf("%-10s | %-10s | %-10s | %-10s | %-5d | %-12s | ", plateno, opno, fleetno, bustype, capacity, busstat);
		if (this.bustype.equals("Seated") || this.bustype.equals("seated")) System.out.printf("%-6.2f | %-6.2f\n", pitchcm, recldeg);
		if (this.bustype.equals("Sleeper") || this.bustype.equals("sleeper")) System.out.printf("%-6.2f | %-6.2f \n", berthlen, berthwid);
	}

	public void displaySimpleInfo() {
		System.out.printf("%-10s | %-30s | %-10s\n", plateno, operatorname, fleetno);
	}

	public void displayReportInfo() {
		System.out.printf("%-10s | %-30s | %-10s | %-6d | %d \n", plateno, operatorname, bustype, capacity, assignments);
	}

	public void setPlateno(String plateno) {this.plateno = plateno;}
	public void setOpno(String opno) {this.opno = opno;}
	public void setFleetno(String fleetno) {this.fleetno = fleetno;}
	public void setbustype(String bustype) {this.bustype = bustype;}
	public void setCapacity(int capacity) {this.capacity = capacity;}
	public void setBusstat(String busstat) {this.busstat = busstat;}
	public void setOperator(String opname) {this.operatorname = opname;}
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
	public int getAssignements() throws NullPointerException {
		return this.assignments;
	}
	public String getOperatorName() throws NullPointerException {
		return this.operatorname;
	}
}

