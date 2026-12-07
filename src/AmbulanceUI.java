import java.util.Scanner;

import enums.EmergencyStatus;
import errors.StatusChangeException;

// For an ambulance team: see the assigned emergency, report progress and location.
public class AmbulanceUI extends RoleUI {

    public AmbulanceUI(Management management, Scanner scanner) {
        super(management, scanner);
    }

    @Override
    public void run() {
        printAmbulances(management.getAmbulances());
        Ambulance ambulance = pickById(management.getAmbulances(), "Which ambulance are you? ID (Enter to go back): ");
        if (ambulance == null) {
            return;
        }

        while (true) {
            String title = "Ambulance " + ambulance.getID() + " (" + (ambulance.getAvalability() ? "available" : "busy") + ")";
            int choice = menu(title,
                    "View my current emergency",
                    "Set status: Responding (on the way)",
                    "Set status: On scene (arrived)",
                    "Update my location",
                    "View my hospitals");
            switch (choice) {
                case 1: showEmergency(ambulance); break;
                case 2: setStatus(ambulance, EmergencyStatus.Responding); break;
                case 3: setStatus(ambulance, EmergencyStatus.On_Scene); break;
                case 4: updateLocation(ambulance); break;
                case 5: printHospitals(ambulance.getHospitals()); break;
                case 0: return;
            }
        }
    }

    private void showEmergency(Ambulance ambulance) {
        if (ambulance.getTicket() == null) {
            System.out.println("You have no emergency assigned.");
            return;
        }
        printTickets(listOf(ambulance.getTicket()));
    }

    private void setStatus(Ambulance ambulance, EmergencyStatus status) {
        EmergencyTicket ticket = ambulance.getTicket();
        if (ticket == null) {
            System.out.println("You have no emergency assigned.");
            return;
        }
        try {
            ambulance.changeEmergencyStatus(status);
            System.out.println("Ticket " + ticket.getID() + " is now " + ticket.getEmergencyStatus() + ".");
        } catch (StatusChangeException e) {
            System.out.println("Not changed: " + e.getMessage());
        }
    }

    private void updateLocation(Ambulance ambulance) {
        ambulance.setLocation(readText("Current location: "));
        System.out.println("Location updated.");
    }
}
