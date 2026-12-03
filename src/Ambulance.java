import java.util.Arrays;

public class Ambulance {
    private Boolean available;
    private Hospital[] hospitals;
    private String location;
    private EmergencyTicket ticket;






    
    public Ambulance(Boolean available, Hospital[] hospitals, String location, EmergencyTicket ticket) {
        this.available = available;
        this.hospitals = hospitals;
        this.location = location;
        this.ticket = ticket;
    }
    
    public Boolean getAvailable() {
        return available;
    }
    public void setAvailable(Boolean available) {
        this.available = available;
    }
    public Hospital[] getHospitals() {
        return hospitals;
    }
    public void setHospitals(Hospital[] hospitals) {
        this.hospitals = hospitals;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public EmergencyTicket getTicket() {
        return ticket;
    }
    public void setTicket(EmergencyTicket ticket) {
        this.ticket = ticket;
    }

    @Override
    public String toString() {
        return "Ambulance [available=" + available + ", hospitals=" + Arrays.toString(hospitals) + ", location="
                + location + ", ticket=" + ticket + "]";
    }

    

}
