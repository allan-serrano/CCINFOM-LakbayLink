
package models;


public class Location_Ref {
    
    private String locationcode;
    private String locationname;
    private String locationcity;

    public Location_Ref(String locationcode, String locationname, String locationcity) {
        this.locationcode = locationcode;
        this.locationname = locationname;
        this.locationcity = locationcity;
    }

    public String getLocationCode() {
        return locationcode;
    }

    public String getLocationName() {
        return locationname;
    }

    public String getLocationCity() {
        return locationcity;
    }

    public void setLocationCode(String locationcode) {
        this.locationcode = locationcode;
    }

    public void setLocationName(String locationname) {
        this.locationname = locationname;
    }

    public void setLocationCity(String locationcity) {
        this.locationcity = locationcity;
    }
 
}
