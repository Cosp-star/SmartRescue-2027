import java.time.*;

import enums.EmergencyStatus;

public class EmergencyTicket extends Identifier{
    private final String location;
    private final LocalDate date;
    private final LocalTime time;
    private final String type;
    private final String severity;
    private final int numOfPatients;
    private EmergencyStatus emergencyStatus;


    public EmergencyTicket(String location, String type, String severity, int numOfPatients) {
        super();
        this.location = location;
        this.type = type;
        this.severity = severity;
        this.numOfPatients = numOfPatients;


        this.date = LocalDate.now();
        this.time = LocalTime.now();
        this.emergencyStatus = EmergencyStatus.Reported;
    }

    public EmergencyTicket(String location, LocalDate date, LocalTime time, String type, String severity,
            int numOfPatients, EmergencyStatus emergencyStatus) {
        this.location = location;
        this.date = date;
        this.time = time;
        this.type = type;
        this.severity = severity;
        this.numOfPatients = numOfPatients;
        this.emergencyStatus = emergencyStatus;
    }




    public String getLocation() {
        return location;
    }


    public LocalDate getDate() {
        return date;
    }


    public LocalTime getTime(){
        return time;
    }


    public String getType() {
        return type;
    }


    public String getSeverity() {
        return severity;
    }


    public int getNumOfPatients() {
        return numOfPatients;
    }


    public EmergencyStatus getEmergencyStatus() {
        return emergencyStatus;
    }


    public void setEmergencyStatus(EmergencyStatus emergencyStatus) {
        this.emergencyStatus = emergencyStatus;
    }


    @Override
    public String toString() {
        return "EmergencyTicket [location=" + location + ", date=" + date + ", time=" + time + ", type=" + type
                + ", severity=" + severity + ", numOfPatients=" + numOfPatients + ", emergencyStatus=" + emergencyStatus + "]";
    }

    

}
