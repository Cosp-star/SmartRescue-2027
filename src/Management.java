import java.util.ArrayList;

import enums.EmergencyStatus;
import errors.StatusChangeError;

public class Management {
    private ArrayList<EmergencyTicket> tickets;
    private ArrayList<Ambulance> ambulances;
    private ArrayList<Hospital> hospitals;


    private  ArrayList<EmergencyTicket> readEmergencyTickets(String filepath){

      

    }

    public Management(ArrayList<EmergencyTicket> tickets, ArrayList<Ambulance> ambulances,
            ArrayList<Hospital> hospitals) {
        this.tickets = tickets;
        this.ambulances = ambulances;
        this.hospitals = hospitals;
    }


    public Management(String filepath) {

    }

    public ArrayList<EmergencyTicket> getTickets() {
        return tickets;
    }

    public void setTickets(ArrayList<EmergencyTicket> tickets) {
        this.tickets = tickets;
    }

    public ArrayList<Ambulance> getAmbulances() {
        return ambulances;
    }

    public void setAmbulances(ArrayList<Ambulance> ambulances) {
        this.ambulances = ambulances;
    }

    public ArrayList<Hospital> getHospitals() {
        return hospitals;
    }

    public void setHospitals(ArrayList<Hospital> hospitals) {
        this.hospitals = hospitals;
    }

    public void changeEmergencyStatus(EmergencyTicket ticket, EmergencyStatus status) throws StatusChangeError{
        EmergencyStatus current_status = ticket.getEmergencyStatus();

        if (status.equals(current_status)){
            throw new StatusChangeError("Same Status");
        }
        if (status.ordinal() <  current_status.ordinal()){
            throw new StatusChangeError("Cannot change status from "+ current_status + " to "+ status);
        }

        ticket.setEmergencyStatus(status);
    }


    
}
