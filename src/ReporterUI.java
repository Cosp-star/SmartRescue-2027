import java.util.Scanner;

import enums.EmergencyStatus;

// For a member of the public reporting an emergency.
public class ReporterUI extends RoleUI {
    private static final String[] SEVERITIES = {"Low", "Medium", "High", "Critical"};

    public ReporterUI(Management management, Scanner scanner) {
        super(management, scanner);
    }

    @Override
    public void run() {
        while (true) {
            int choice = menu("Report an Emergency",
                    "Report a new emergency",
                    "Check on my report");
            switch (choice) {
                case 1: reportEmergency(); break;
                case 2: checkReport(); break;
                case 0: return;
            }
        }
    }

    private void reportEmergency() {
        String location = readText("Where is the emergency? ");
        String type = readText("What happened (for example Accident, Fire, Cardiac)? ");

        System.out.println("How serious is it?");
        for (int i = 0; i < SEVERITIES.length; i++) {
            System.out.println("  " + (i + 1) + ". " + SEVERITIES[i]);
        }
        String severity = SEVERITIES[readInt("Choose: ", 1, SEVERITIES.length) - 1];

        int patients = readInt("How many people need help? ", 1, 1000);

        EmergencyTicket ticket = new EmergencyTicket(location, type, severity, patients);
        management.addTicket(ticket);

        System.out.println();
        System.out.println("Thank you, help is being arranged.");
        System.out.println("Your report number is " + ticket.getID() + ". Keep it to check on your report.");
    }

    // The public only sees their own report, so no list of tickets is shown here.
    private void checkReport() {
        EmergencyTicket ticket = pickById(management.getTickets(), "Your report number (Enter to cancel): ");
        if (ticket == null) {
            return;
        }

        System.out.println();
        System.out.println("Report " + ticket.getID() + ": " + ticket.getType() + " at " + ticket.getLocation());
        System.out.println(describe(ticket.getEmergencyStatus()));

        Ambulance ambulance = ambulanceFor(ticket);
        if (ambulance != null) {
            System.out.println("Ambulance " + ambulance.getID() + " is assigned (last location: " + ambulance.getLocation() + ").");
        }
    }

    // The status in plain words for the person who reported it.
    private String describe(EmergencyStatus status) {
        switch (status) {
            case Reported:   return "Received, waiting to be checked by an operator.";
            case Verified:   return "Checked by an operator, an ambulance is being arranged.";
            case Responding: return "An ambulance is on its way.";
            case On_Scene:   return "The ambulance team has arrived.";
            case Resolved:   return "The patients have been admitted to hospital.";
            case Closed:     return "This report is closed.";
            default:         return "Status: " + status;
        }
    }
}
