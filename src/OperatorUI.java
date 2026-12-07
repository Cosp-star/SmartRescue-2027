import java.util.ArrayList;
import java.util.Scanner;

import enums.EmergencyStatus;
import errors.StatusChangeException;

// For the management team (operator): verifies reports, sends ambulances, manages records and ends the day.
public class OperatorUI extends RoleUI {
    private final String hospitalPath;
    private final String ticketPath;
    private final String ambulancePath;
    private boolean dayEnded = false;

    public OperatorUI(Management management, Scanner scanner,
            String hospitalPath, String ticketPath, String ambulancePath) {
        super(management, scanner);
        this.hospitalPath = hospitalPath;
        this.ticketPath = ticketPath;
        this.ambulancePath = ambulancePath;
    }

    public boolean isDayEnded() {
        return dayEnded;
    }

    @Override
    public void run() {
        while (!dayEnded) {
            int choice = menu("Operator",
                    "View active tickets",
                    "Verify a ticket (also closes exact duplicates)",
                    "Assign an ambulance to a ticket",
                    "Change a ticket's status",
                    "View ambulances",
                    "View hospitals",
                    "Add a hospital",
                    "Add an ambulance",
                    "Remove a ticket, ambulance or hospital",
                    "End the day (export files and exit)");
            switch (choice) {
                case 1: printTickets(activeTickets()); break;
                case 2: verifyTicket(); break;
                case 3: assignAmbulance(); break;
                case 4: changeStatus(); break;
                case 5: printAmbulances(management.getAmbulances()); break;
                case 6: printHospitals(management.getHospitals()); break;
                case 7: addHospital(); break;
                case 8: addAmbulance(); break;
                case 9: removeRecord(); break;
                case 10: endDay(); break;
                case 0: return;
            }
        }
    }

    private void verifyTicket() {
        ArrayList<EmergencyTicket> reported = new ArrayList<>();
        for (EmergencyTicket t : management.getTickets()) {
            if (t.getEmergencyStatus() == EmergencyStatus.Reported) {
                reported.add(t);
            }
        }
        System.out.println("Tickets waiting to be verified:");
        printTickets(reported);
        EmergencyTicket ticket = pickById(reported, "Ticket ID to verify (Enter to cancel): ");
        if (ticket == null) {
            return;
        }

        int closedBefore = countClosed();
        management.verifyTicket(ticket.getID());
        int duplicatesClosed = countClosed() - closedBefore;

        try {
            management.changeEmergencyStatus(ticket, EmergencyStatus.Verified);
            System.out.println("Ticket " + ticket.getID() + " verified. Duplicates closed: " + duplicatesClosed + ".");
        } catch (StatusChangeException e) {
            System.out.println("Not verified: " + e.getMessage());
        }
    }

    private int countClosed() {
        int count = 0;
        for (EmergencyTicket t : management.getTickets()) {
            if (t.getEmergencyStatus() == EmergencyStatus.Closed) {
                count++;
            }
        }
        return count;
    }

    private void assignAmbulance() {
        ArrayList<EmergencyTicket> waiting = new ArrayList<>();
        for (EmergencyTicket t : activeTickets()) {
            if (ambulanceFor(t) == null && t.getEmergencyStatus() != EmergencyStatus.Resolved) {
                waiting.add(t);
            }
        }
        System.out.println("Tickets without an ambulance:");
        printTickets(waiting);
        EmergencyTicket ticket = pickById(waiting, "Ticket ID (Enter to cancel): ");
        if (ticket == null) {
            return;
        }
        if (ticket.getEmergencyStatus() == EmergencyStatus.Reported
                && !readYesNo("This ticket hasn't been verified yet. Assign an ambulance anyway?")) {
            return;
        }

        ArrayList<Ambulance> available = management.identifyAvailableAmbulances();
        System.out.println("Available ambulances:");
        printAmbulances(available);
        Ambulance ambulance = pickById(available, "Ambulance ID (Enter to cancel): ");
        if (ambulance == null) {
            return;
        }

        try {
            management.assignTicketToAmbulance(ambulance.getID(), ticket);
            System.out.println("Ambulance " + ambulance.getID() + " is now assigned to ticket " + ticket.getID() + ".");
        } catch (Exception e) {
            // assignTicketToAmbulance throws when the ambulance is already busy
            System.out.println("Not assigned: " + e.getMessage());
        }
    }

    private void changeStatus() {
        printTickets(activeTickets());
        EmergencyTicket ticket = pickById(activeTickets(), "Ticket ID (Enter to cancel): ");
        if (ticket == null) {
            return;
        }

        EmergencyStatus[] statuses = EmergencyStatus.values();
        System.out.println("Current status: " + ticket.getEmergencyStatus());
        for (int i = 0; i < statuses.length; i++) {
            System.out.println("  " + (i + 1) + ". " + statuses[i]);
        }
        EmergencyStatus newStatus = statuses[readInt("New status: ", 1, statuses.length) - 1];

        try {
            management.changeEmergencyStatus(ticket, newStatus);
            System.out.println("Ticket " + ticket.getID() + " is now " + newStatus + ".");
        } catch (StatusChangeException e) {
            System.out.println("Not changed: " + e.getMessage());
        }
    }

    private void addHospital() {
        String name = readText("Hospital name: ");
        // ambulances find their hospitals by name when the files are read, so names must be unique
        for (Hospital h : management.getHospitals()) {
            if (h.getName().equalsIgnoreCase(name)) {
                System.out.println("There is already a hospital called " + h.getName() + ".");
                return;
            }
        }
        int beds = readInt("Available beds: ", 0, 100000);
        int capacity = readInt("Emergency capacity: ", 0, 100000);
        String specialty = readText("Medical specialty: ");

        Hospital hospital = new Hospital(name, beds, capacity, specialty);
        management.addHospital(hospital);
        System.out.println("Hospital added with ID " + hospital.getID() + ".");
    }

    private void addAmbulance() {
        String location = readText("Where is the ambulance now? ");

        ArrayList<Hospital> chosen = new ArrayList<>();
        printHospitals(management.getHospitals());
        System.out.println("Add the hospitals this ambulance can take patients to, one at a time.");
        while (true) {
            ArrayList<Hospital> remaining = new ArrayList<>();
            for (Hospital h : management.getHospitals()) {
                if (!chosen.contains(h)) {
                    remaining.add(h);
                }
            }
            if (remaining.isEmpty()) {
                break;
            }
            Hospital hospital = pickById(remaining, "Hospital ID (Enter when done): ");
            if (hospital == null) {
                break;
            }
            chosen.add(hospital);
        }

        Ambulance ambulance = new Ambulance(true, chosen, location, null);
        management.addAmbulance(ambulance);
        System.out.println("Ambulance added with ID " + ambulance.getID() + ".");
    }

    private void removeRecord() {
        int kind = readInt("Remove 1) a ticket  2) an ambulance  3) a hospital  0) cancel: ", 0, 3);

        if (kind == 1) {
            printTickets(management.getTickets());
            EmergencyTicket ticket = pickById(management.getTickets(), "Ticket ID (Enter to cancel): ");
            if (ticket == null || !readYesNo("Remove ticket " + ticket.getID() + "?")) {
                return;
            }
            // free the ambulance that was working on it
            Ambulance ambulance = ambulanceFor(ticket);
            if (ambulance != null) {
                ambulance.unassignTicket();
                ambulance.setAvalability(true);
            }
            management.removeTicket(ticket.getID());
            System.out.println("Ticket removed.");

        } else if (kind == 2) {
            printAmbulances(management.getAmbulances());
            Ambulance ambulance = pickById(management.getAmbulances(), "Ambulance ID (Enter to cancel): ");
            if (ambulance == null || !readYesNo("Remove ambulance " + ambulance.getID() + "?")) {
                return;
            }
            management.removeAmbulance(ambulance.getID());
            System.out.println("Ambulance removed.");

        } else if (kind == 3) {
            printHospitals(management.getHospitals());
            Hospital hospital = pickById(management.getHospitals(), "Hospital ID (Enter to cancel): ");
            if (hospital == null || !readYesNo("Remove " + hospital.getName() + "?")) {
                return;
            }
            // ambulances should stop taking patients there
            for (Ambulance a : management.getAmbulances()) {
                if (a.getHospitals() != null) {
                    a.getHospitals().remove(hospital);
                }
            }
            management.removeHospital(hospital.getID());
            System.out.println("Hospital removed.");
        }
    }

    private void endDay() {
        if (!readYesNo("Export today's data and close the program?")) {
            return;
        }
        management.outputLogs(hospitalPath, ticketPath, ambulancePath);
        System.out.println("Saved to " + hospitalPath + ", " + ticketPath + " and " + ambulancePath + ". Goodbye.");
        dayEnded = true;
    }
}
