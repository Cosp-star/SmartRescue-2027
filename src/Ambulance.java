import java.util.ArrayList;

import enums.EmergencyStatus;
import errors.StatusChangeException;

public class Ambulance extends Identifier{
    private Boolean available;
    private ArrayList<Hospital> hospitals;
    private String location;
    private EmergencyTicket ticket;

    
    public Ambulance(boolean available, ArrayList<Hospital> hospitals, String location, EmergencyTicket ticket) {
        super();
        this.available = available;
        this.hospitals = hospitals;
        this.location = location;
        this.ticket = ticket;
    }
    
    public boolean getAvalability() {
        return available;
    }
    public void setAvalability(boolean available) {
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
    public void changeEmergencyStatus(EmergencyStatus status) throws StatusChangeException{
        try{
            if (status == EmergencyStatus.Responding || status == EmergencyStatus.On_Scene){
                if (status == EmergencyStatus.Responding && ticket.getEmergencyStatus() == EmergencyStatus.On_Scene){
                    // "no going backwards" check
                    throw new StatusChangeException("Cannot change emergency status from 'On scene' to 'Responding' ");
                }
                ticket.setEmergencyStatus(status);
            }
            else{
                throw new StatusChangeException("can only change emergency status to the following:\n Responding, On_Scene");
            }
        }
        catch (NullPointerException e){
            System.err.println("ambulance does not have a Ticket assigned.");
        }
    }


    @Override
    public String toString() {
        return "Ambulance [available=" + available + ", hospitals=" + hospitals + ", location=" + location + ", ticket="
                + ticket + "]";
    }

    

    

}
