import java.util.ArrayList;

import enums.EmergencyStatus;
import errors.StatusChangeError;

public class Ambulance {
    private Boolean available;
    private ArrayList<Hospital> hospitals;
    private String location;
    private EmergencyTicket ticket;

    
    public Ambulance(Boolean available, ArrayList<Hospital> hospitals, String location, EmergencyTicket ticket) {
        super();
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
    public ArrayList<Hospital> getHospitals() {
        return hospitals;
    }
    public void setHospitals(ArrayList<Hospital> hospitals) {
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
    public void assignTicket(EmergencyTicket ticket) {
        this.ticket = ticket;
    }
    public void unassignTicket() {
        this.ticket = null;
    }
    public void changeEmergencyStatus(EmergencyStatus status) throws StatusChangeError{
        if (status.ordinal() == 2 || status.ordinal() == 3){
            ticket.setEmergencyStatus(status);
        }
        else{
            throw new StatusChangeError("can only change emergency status to the following:\n Responding, On_Scene");
        }
    }


    @Override
    public String toString() {
        return "Ambulance [available=" + available + ", hospitals=" + hospitals + ", location=" + location + ", ticket="
                + ticket + "]";
    }

    

    

}
