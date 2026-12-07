import java.util.ArrayList;
import java.util.Scanner;

import enums.EmergencyStatus;
import errors.StatusChangeException;

// For hospital staff: keep bed numbers up to date, see ambulances heading here, and admit patients.
public class HospitalUI extends RoleUI {

    public HospitalUI(Management management, Scanner scanner) {
        super(management, scanner);
    }

    @Override
    public void run() {
        printHospitals(management.getHospitals());
        Hospital hospital = pickById(management.getHospitals(), "Which hospital are you? ID (Enter to go back): ");
        if (hospital == null) {
            return;
        }

        while (true) {
            int choice = menu(hospital.getName(),
                    "View my details",
                    "Update available beds",
                    "Update emergency capacity",
                    "View incoming ambulances",
                    "Admit patients from an ambulance");
            switch (choice) {
                case 1: printHospitals(listOf(hospital)); break;
                case 2:
                    hospital.setAvailableBeds(readInt("Available beds now: ", 0, 100000));
                    System.out.println("Beds updated.");
                    break;
                case 3:
                    hospital.setEmergencyCapacity(readInt("Emergency capacity now: ", 0, 100000));
                    System.out.println("Capacity updated.");
                    break;
                case 4: printIncoming(incoming(hospital)); break;
                case 5: admitPatients(hospital); break;
                case 0: return;
            }
        }
    }

    // Ambulances that can bring patients here and are working on an emergency right now.
    private ArrayList<Ambulance> incoming(Hospital hospital) {
        ArrayList<Ambulance> result = new ArrayList<>();
        for (Ambulance a : management.getAmbulances()) {
            EmergencyTicket t = a.getTicket();
            if (t == null || a.getHospitals() == null || !a.getHospitals().contains(hospital)) {
                continue;
            }
            if (t.getEmergencyStatus() == EmergencyStatus.Responding || t.getEmergencyStatus() == EmergencyStatus.On_Scene) {
                result.add(a);
            }
        }
        return result;
    }

    private void printIncoming(ArrayList<Ambulance> list) {
        if (list.isEmpty()) {
            System.out.println("  (no ambulances heading here)");
            return;
        }
        System.out.printf("  %-10s %-7s %-11s %-9s %-14s %-9s %s%n",
                "Ambulance", "Ticket", "Status", "Severity", "Type", "Patients", "Ambulance location");
        for (Ambulance a : list) {
            EmergencyTicket t = a.getTicket();
            System.out.printf("  %-10d %-7d %-11s %-9s %-14s %-9d %s%n",
                    a.getID(), t.getID(), t.getEmergencyStatus(), t.getSeverity(), t.getType(),
                    t.getNumOfPatients(), a.getLocation());
        }
    }

    // Patients arrive with an ambulance that is on scene. Admitting them uses beds,
    // marks the emergency Resolved and frees the ambulance. The operator closes the ticket afterwards.
    private void admitPatients(Hospital hospital) {
        ArrayList<Ambulance> arriving = new ArrayList<>();
        for (Ambulance a : incoming(hospital)) {
            if (a.getTicket().getEmergencyStatus() == EmergencyStatus.On_Scene) {
                arriving.add(a);
            }
        }
        System.out.println("Ambulances on scene that can bring patients here:");
        printIncoming(arriving);
        Ambulance ambulance = pickById(arriving, "Ambulance ID (Enter to cancel): ");
        if (ambulance == null) {
            return;
        }

        EmergencyTicket ticket = ambulance.getTicket();
        int patients = ticket.getNumOfPatients();
        if (patients > hospital.getAvailableBeds()) {
            System.out.println("Not enough beds: " + patients + " patient(s), " + hospital.getAvailableBeds() + " bed(s) free.");
            return;
        }

        try {
            management.changeEmergencyStatus(ticket, EmergencyStatus.Resolved);
        } catch (StatusChangeException e) {
            System.out.println("Could not admit: " + e.getMessage());
            return;
        }
        hospital.setAvailableBeds(hospital.getAvailableBeds() - patients);
        ambulance.unassignTicket();
        ambulance.setAvalability(true);

        System.out.println(patients + " patient(s) admitted. Beds left: " + hospital.getAvailableBeds()
                + ". Ambulance " + ambulance.getID() + " is available again.");
    }
}
