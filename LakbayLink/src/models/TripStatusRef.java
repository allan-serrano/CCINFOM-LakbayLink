package models;

public class TripStatusRef {
    
    private String statusno;
    private String statusname;
    private String statusdescription;

    public TripStatusRef(String statusno, String statusname, String statusdescription) {
        this.statusno = statusno;
        this.statusname = statusname;
        this.statusdescription = statusdescription;
    }

    public String getStatusno() {
        return statusno;
    }

    public String getStatusname() {
        return statusname;
    }

    public String getStatusdescription() {
        return statusdescription;
    }

    public void setStatusno(String statusno) {
        this.statusno = statusno;
    }

    public void setStatusname(String statusname) {
        this.statusname = statusname;
    }

    public void setStatusdescription(String statusdescription) {
        this.statusdescription = statusdescription;
    }
}
