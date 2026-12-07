import java.util.ArrayList;
import java.util.Scanner;

import enums.EmergencyStatus;

// Shared code for every console menu: reading input safely, picking records by ID, and printing tables.
public abstract class RoleUI {
    protected final Management management;
    protected final Scanner scanner;

    public RoleUI(Management management, Scanner scanner) {
        this.management = management;
        this.scanner = scanner;
    }

    // Shows this role's menu until the user goes back.
    public abstract void run();

    // Input ---------------------------------------------------

    // Keeps asking until the user types something that isn't blank.
    protected String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Please type something.");
        }
    }

    // Keeps asking until the user types a whole number from min to max.
    protected int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readText(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // not a number: fall through to the message below
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    protected boolean readYesNo(String prompt) {
        while (true) {
            String text = readText(prompt + " (y/n): ").toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    // Asks for the ID of one record in the list and returns it, or null if the user just presses Enter.
    // Works for tickets, ambulances and hospitals because they all extend Identifier.
    protected <T extends Identifier> T pickById(ArrayList<T> options, String prompt) {
        if (options == null || options.isEmpty()) {
            System.out.println("There is nothing to choose from.");
            return null;
        }
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (text.isEmpty()) {
                return null;
            }
            try {
                int id = Integer.parseInt(text);
                for (T option : options) {
                    if (option.getID() == id) {
                        return option;
                    }
                }
            } catch (NumberFormatException e) {
                // not a number: fall through to the message below
            }
            System.out.println("There is no record with that ID here.");
        }
    }

    // Prints a numbered menu with "0. Back" and returns the number chosen.
    protected int menu(String title, String... options) {
        System.out.println();
        System.out.println("===== " + title + " =====");
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        System.out.println("0. Back");
        return readInt("Choose: ", 0, options.length);
    }

    // Lookups -------------------------------------------------

    // Tickets that are not closed yet.
    protected ArrayList<EmergencyTicket> activeTickets() {
        ArrayList<EmergencyTicket> active = new ArrayList<>();
        for (EmergencyTicket t : management.getTickets()) {
            if (t.getEmergencyStatus() != EmergencyStatus.Closed) {
                active.add(t);
            }
        }
        return active;
    }

    // The ambulance currently working on this ticket, or null if there isn't one.
    protected Ambulance ambulanceFor(EmergencyTicket ticket) {
        if (ticket == null) {
            return null;
        }
        for (Ambulance a : management.getAmbulances()) {
            if (a.getTicket() == ticket) {
                return a;
            }
        }
        return null;
    }

    protected <T> ArrayList<T> listOf(T item) {
        ArrayList<T> list = new ArrayList<>();
        list.add(item);
        return list;
    }

    // Tables --------------------------------------------------

    protected void printTickets(ArrayList<EmergencyTicket> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("  (no tickets)");
            return;
        }
        System.out.printf("  %-4s %-11s %-9s %-14s %-9s %-10s %-22s %s%n",
                "ID", "Status", "Severity", "Type", "Patients", "Ambulance", "Location", "Reported");
        for (EmergencyTicket t : list) {
            Ambulance a = ambulanceFor(t);
            System.out.printf("  %-4d %-11s %-9s %-14s %-9d %-10s %-22s %tF %tR%n",
                    t.getID(), t.getEmergencyStatus(), t.getSeverity(), t.getType(), t.getNumOfPatients(),
                    a == null ? "-" : String.valueOf(a.getID()), t.getLocation(), t.getDate(), t.getTime());
        }
    }

    protected void printAmbulances(ArrayList<Ambulance> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("  (no ambulances)");
            return;
        }
        System.out.printf("  %-4s %-10s %-22s %-7s %s%n", "ID", "Status", "Location", "Ticket", "Hospitals");
        for (Ambulance a : list) {
            ArrayList<String> names = new ArrayList<>();
            if (a.getHospitals() != null) {
                for (Hospital h : a.getHospitals()) {
                    names.add(h.getName());
                }
            }
            System.out.printf("  %-4d %-10s %-22s %-7s %s%n",
                    a.getID(), a.getAvalability() ? "Available" : "Busy", a.getLocation(),
                    a.getTicket() == null ? "-" : String.valueOf(a.getTicket().getID()), String.join(", ", names));
        }
    }

    protected void printHospitals(ArrayList<Hospital> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("  (no hospitals)");
            return;
        }
        System.out.printf("  %-4s %-25s %-6s %-9s %s%n", "ID", "Name", "Beds", "Capacity", "Specialty");
        for (Hospital h : list) {
            System.out.printf("  %-4d %-25s %-6d %-9d %s%n",
                    h.getID(), h.getName(), h.getAvailableBeds(), h.getEmergencyCapacity(), h.getMedicalSpecialty());
        }
    }
}
