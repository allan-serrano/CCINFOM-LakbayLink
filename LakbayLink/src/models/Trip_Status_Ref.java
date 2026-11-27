package models;

public class Trip_Status_Ref {
    
    private String statusno;
    private String statusname;
    private String statusdescription;

    public Trip_Status_Ref(String statusno, String statusname, String statusdescription) {
        this.statusno = statusno;
        this.statusname = statusname;
        this.statusdescription = statusdescription;
    }

    public String getStatusNo() {
        return statusno;
    }

    public String getStatusName() {
        return statusname;
    }

    public String getStatusDescription() {
        return statusdescription;
    }

    public void setStatusNo(String statusno) {
        this.statusno = statusno;
    }

    public void setStatusName(String statusname) {
        this.statusname = statusname;
    }

    public void setStatusDescription(String statusdescription) {
        this.statusdescription = statusdescription;
    }
}
