package models;

import java.math.*;
import java.time.LocalDateTime;

public class Trips {
	
	
    private String tripno;
    private String plateno;
    private String orgcode;
    private String dstcode;
    private LocalDateTime departs;
    private LocalDateTime arrives;
    private BigDecimal fare;
    private String statno;
    
    
    //Note: During Trips Creating in Service, it will be recorded with statno = "TS-01", which would be the "Scheduled"
    public Trips(String tripno, String plateno, String orgcode, String dstcode, LocalDateTime departs, LocalDateTime arrives, BigDecimal fare){
        this.tripno = tripno;
        this.plateno = plateno;
        this.orgcode = orgcode;
        this.dstcode = dstcode;
        this.departs = departs;
        this.arrives = arrives;
        this.fare = fare;
    }
    public Trips(String tripno, String plateno, String orgcode, String dstcode, LocalDateTime departs, LocalDateTime arrives, BigDecimal fare, String statno){
        this.tripno = tripno;
        this.plateno = plateno;
        this.orgcode = orgcode;
        this.dstcode = dstcode;
        this.departs = departs;
        this.arrives = arrives;
        this.fare = fare;
        this.statno = statno;
    }

    public String getTripno() {
        return tripno;
    }

    public String getPlateno() {
        return plateno;
    }

    public String getOrgcode() {
        return orgcode;
    }

    public String getDstcode() {
        return dstcode;
    }

    public LocalDateTime getDeparts() {
        return departs;
    }

    public LocalDateTime getArrives() {
        return arrives;
    }

    public BigDecimal getFare() {
        return fare;
    }

    public String getStatusref() {
        return statno;
    }

    public void setTripno(String tripno) {
        this.tripno = tripno;
    }

    public void setPlateno(String plateno) {
        this.plateno = plateno;
    }

    public void setOrgcode(String orgcode) {
        this.orgcode = orgcode;
    }

    public void setDstcode(String dstcode) {
        this.dstcode = dstcode;
    }

    public void setDeparts(LocalDateTime departs) {
        this.departs = departs;
    }

    public void setArrives(LocalDateTime arrives) {
        this.arrives = arrives;
    }

    public void setFare(BigDecimal fare) {
        this.fare = fare;
    }

    public void setStatusref(String statno) {
        this.statno = statno;
    }

    
	
}