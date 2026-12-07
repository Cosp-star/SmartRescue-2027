import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;

import enums.EmergencyStatus;
import errors.StatusChangeException;

public class Management {
    private ArrayList<EmergencyTicket> tickets;
    private ArrayList<Ambulance> ambulances;
    private ArrayList<Hospital> hospitals;

    // Constructor -------------------------------------

    private ArrayList<EmergencyTicket> readEmergencyTickets(String filepath) {
    ArrayList<EmergencyTicket> tickets = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
        String line;
        int lineNumber = 0;

        while ((reader.readLine()) != null) {
            lineNumber++;
            line = reader.readLine();
            line = line.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(",");
            if (parts.length < 4) {
                System.err.println("Skipping malformed line " + lineNumber + ": " + line);
                continue;
            }

            try {
                String location = parts[0].trim();
                String type = parts[1].trim();
                String severity = parts[2].trim();
                int numOfPatients = Integer.parseInt(parts[3].trim());

                tickets.add(new EmergencyTicket(location, type, severity, numOfPatients));
            } catch (NumberFormatException e) {
                System.err.println("Invalid number on line " + lineNumber + ": " + line);
            }
        }
    } catch (FileNotFoundException e) {
        System.err.println("File not found: " + filepath);
    } catch (IOException e) {
        System.err.println("Error reading file: " + e.getMessage());
    }

    return tickets;
}

    private ArrayList<Ambulance> readAmbulances(String filepath) {
    ArrayList<Ambulance> ambulances = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
        String line;
        int lineNumber = 0;

        while ((reader.readLine()) != null) {
            lineNumber++;
            line = reader.readLine();
            line = line.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(",", -1);
            if (parts.length < 4) {
                System.err.println("Skipping malformed line " + lineNumber + ": " + line);
                continue;
            }

            try {
                // ambulance.getAvalability()
                Boolean available = Boolean.parseBoolean(parts[0].trim());


                // ambulance.getHospitals()
                ArrayList<Hospital> ambulanceHospitals = new ArrayList<>();
                for (String name : parts[1].split(";")) {
                    name = name.trim();
                    if (name.isEmpty()) {
                        continue;
                    }

                    Hospital found = null;
                    for (Hospital h : this.hospitals) {
                        if (h.getName().equalsIgnoreCase(name)) {
                            found = h;
                            break;
                        }
                    }

                    if (found != null) {
                        ambulanceHospitals.add(found);
                    } else {
                        System.err.println("Unknown hospital \"" + name + "\" on line " + lineNumber);
                    }
                }

                 // ambulance.getLocation()
                String location = parts[2].trim();

                // ambulance.getTicket()
                EmergencyTicket ticket = null;
                String ticketText = parts[3].trim();
                if (!ticketText.isEmpty()) {
                    int ticketId = Integer.parseInt(ticketText);
                    for (EmergencyTicket t : this.tickets) {
                        if (t.getID() == ticketId) {
                            ticket = t;
                            break;
                        }
                    }

                    if (ticket == null) {
                        System.err.println("No ticket with ID " + ticketId + " on line " + lineNumber);
                    }
                }

                ambulances.add(new Ambulance(available, ambulanceHospitals, location, ticket));
            } catch (NumberFormatException e) {
                System.err.println("Invalid number on line " + lineNumber + ": " + line);
            }
        }
    } catch (FileNotFoundException e) {
        System.err.println("File not found: " + filepath);
    } catch (IOException e) {
        System.err.println("Error reading file: " + e.getMessage());
    }

    return ambulances;
}

    private ArrayList<Hospital> readHospitals(String filepath){
            ArrayList<Hospital> hospitals = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
        String line;
        int lineNumber = 0;

        while ((reader.readLine()) != null) {
            lineNumber++;
            line = reader.readLine();
            line = line.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(",");
            if (parts.length < 4) {
                System.err.println("Skipping malformed line " + lineNumber + ": " + line);
                continue;
            }

            try {
                String name = parts[0].trim();
                int availableBeds = Integer.parseInt(parts[1].trim());
                int emergencyCapacity =Integer.parseInt( parts[2].trim());
                String medicalSpecialty = parts[3].trim();

                hospitals.add(new Hospital(name, availableBeds, emergencyCapacity, medicalSpecialty));
            } catch (NumberFormatException e) {
                System.err.println("Invalid number on line " + lineNumber + ": " + line);
            }
        }
    } catch (FileNotFoundException e) {
        System.err.println("File not found: " + filepath);
    } catch (IOException e) {
        System.err.println("Error reading file: " + e.getMessage());
    }

        return hospitals;
    }


    public Management(String hospitalPath, String ticketPath, String ambulancePath ) {
        this.hospitals = readHospitals(hospitalPath);
        this.tickets = readEmergencyTickets(ticketPath);
        this.ambulances = readAmbulances(ambulancePath);
        
    }


    public Management(ArrayList<EmergencyTicket> tickets, ArrayList<Ambulance> ambulances,

            ArrayList<Hospital> hospitals) {
        this.tickets = tickets;
        this.ambulances = ambulances;
        this.hospitals = hospitals;
    }

    // ---------------------------------------------------------


    // Getters And setters -------------------------------------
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

    // ---------------------------------------------------------


    // Management actions -------------------------------------

    private EmergencyTicket findTicketById(int id) {
    for (EmergencyTicket ticket : tickets) {
        if (ticket.getID() == id) {
            return ticket;
        }
    }
    return null;
}
    private Ambulance findAmbulanceById(int id) {
    for (Ambulance a : ambulances) {
        if (a.getID() == id) {
            return a;
        }
    }
    return null;
}
    private String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase()
                .replaceAll("[^a-z0-9 ]", " ")   // punctuation becomes a space
                .replaceAll("\\s+", " ")         // many spaces become one
                .trim();
    }

    public void changeEmergencyStatus(EmergencyTicket ticket, EmergencyStatus status) throws StatusChangeException{
        EmergencyStatus current_status = ticket.getEmergencyStatus();

        if (status.equals(current_status)){
            throw new StatusChangeException("Same Status");
        }
        if (status.ordinal() <  current_status.ordinal()){
            throw new StatusChangeException("Cannot change status from "+ current_status + " to "+ status);
        }

        if (status == EmergencyStatus.Closed){
            for(Ambulance a: ambulances){
                if (a.getTicket().equals(ticket)){
                    a.unassignTicket();
                    a.setAvalability(true);
                }
            }
        }

        ticket.setEmergencyStatus(status);
    }

    public void assignTicketToAmbulance(int ambulanceId, EmergencyTicket t)throws Exception{
        Ambulance ambulance = findAmbulanceById(ambulanceId);
        if(ambulance.getAvalability()){
            ambulance.setAvalability(false);
        }
        else{throw new Exception("Ambulance is unavailable.");}
        if(ambulance.getTicket() != null) System.err.println("Warning: ambulance already contains a ticket:" + ambulance.getTicket() + "overwriting...");
        ambulance.assignTicket(t);
    }

    // this only removes absolute duplicates, the exact similar words. manual verification is still required
    public void verifyTicket(int ticketId){
         EmergencyTicket t = findTicketById(ticketId);
        if (t == null) {
        System.err.println("No ticket with ID " + ticketId);
        return;
        }


        for(EmergencyTicket ticket : tickets){

            // skips the ticket being verified
            if (ticket.getID() == ticketId) continue;
            // stops verifying a duplicate report from closing the original when an ambulance is already handling it
            if (ticket.getEmergencyStatus() != EmergencyStatus.Reported) continue;

            String location = normalize(ticket.getLocation());
            String type = normalize(ticket.getType());
            String severity = normalize(ticket.getSeverity());
            int numOfPatients = ticket.getNumOfPatients();

            boolean sameLocation = location.equals(normalize(t.getLocation()));
            boolean sameType = type.equals(normalize(t.getType()));
            boolean sameSeverity = severity.equals(normalize(t.getSeverity()));
            boolean sameNumOfPatients = numOfPatients == t.getNumOfPatients();

            if (sameLocation && sameType && sameSeverity && sameNumOfPatients){
                ticket.setEmergencyStatus(EmergencyStatus.Closed);
            }
        }
    }

    public void displayTickets(){
        System.out.println("------------------------------------------------------");
        System.out.println("------------  Current Active Tickets  ----------------\n\n\n\n");
        for (EmergencyTicket ticket: tickets){
            if(ticket.getEmergencyStatus() == EmergencyStatus.Closed) continue;

            System.out.println(ticket.toString()+'\n');
        }
        System.out.println("------------------------------------------------------");
    }
    
    public void displayAmbulances(){
        System.out.println("------------------------------------------------------");
        System.out.println("------------  Current Available Ambulances  ----------------\n\n\n\n");
        for (Ambulance ambulance: ambulances){
            if(!ambulance.getAvalability()) continue;

            System.out.println(ambulance.toString() + '\n');
        }
        System.out.println("------------------------------------------------------");
    }

    public ArrayList<Ambulance> identifyAvailableAmbulances(){
        ArrayList<Ambulance> available = new ArrayList<Ambulance>();

        for (Ambulance ambulance: ambulances){
            if (ambulance.getAvalability()) available.add(ambulance);
        }
        return available;
    }

    public void removeTicket(int ID){
        tickets.removeIf(ticket -> ticket.getID() == ID);
    }
    public void removeHospital(int ID){
        hospitals.removeIf(hosptal -> hosptal.getID() == ID);
    }
    public void removeAmbulance(int ID){
        ambulances.removeIf(ambulance -> ambulance.getID() == ID);
    }
    public void addTicket(EmergencyTicket ticket){
        tickets.add(ticket);
    }
    public void addHospital(Hospital hospital){
        hospitals.add(hospital);
    }
    public void addAmbulance(Ambulance ambulance){
        ambulances.add(ambulance);
    }


    private void writeHospitals(String filepath) {
    try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
        writer.println("# Exported " + LocalDateTime.now().withNano(0));
        writer.println("# name,availableBeds,emergencyCapacity,medicalSpecialty");

        for (Hospital h : hospitals) {
            writer.println(toField(h.getName()) + "," + h.getAvailableBeds() + ","
                    + h.getEmergencyCapacity() + "," + toField(h.getMedicalSpecialty()));
        }
    } catch (IOException e) {
        System.err.println("Error writing file " + filepath + ": " + e.getMessage());
    }
}

private void writeTickets(String filepath) {
    try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
        writer.println("# Exported " + LocalDateTime.now().withNano(0));
        writer.println("# location,type,severity,numOfPatients");

        for (EmergencyTicket t : tickets) {
            String line = toField(t.getLocation()) + "," + toField(t.getType()) + ","
                    + toField(t.getSeverity()) + "," + t.getNumOfPatients();

            if (t.getEmergencyStatus() == EmergencyStatus.Closed) {
                // starts with '#', so it stays in the file as a record but is skipped when read back
                writer.println("# CLOSED: " + line);
            } else {
                writer.println(line);
            }
        }
    } catch (IOException e) {
        System.err.println("Error writing file " + filepath + ": " + e.getMessage());
    }
}

private void writeAmbulances(String filepath, ArrayList<EmergencyTicket> openTickets) {
    // IDs start again from 0 on the next run. Hospitals are read first, then tickets,
    // so the open ticket at position i will get the ID (number of hospitals + i).
    int firstTicketId = hospitals.size();

    try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
        writer.println("# Exported " + LocalDateTime.now().withNano(0));
        writer.println("# available,hospitals,location,ticketId");

        for (Ambulance a : ambulances) {
            ArrayList<String> names = new ArrayList<>();
            if (a.getHospitals() != null) {
                for (Hospital h : a.getHospitals()) {
                    names.add(toField(h.getName()));
                }
            }
            String hospitalNames = String.join(";", names);

            // empty when the ambulance has no ticket, or its ticket was closed or removed
            String ticketId = "";
            int index = openTickets.indexOf(a.getTicket());
            if (index != -1) {
                ticketId = String.valueOf(firstTicketId + index);
            }

            writer.println(a.getAvalability() + "," + hospitalNames + ","
                    + toField(a.getLocation()) + "," + ticketId);
        }
    } catch (IOException e) {
        System.err.println("Error writing file " + filepath + ": " + e.getMessage());
    }
}

    public void outputLogs(String hospitalPath, String ticketPath, String ambulancePath) {
    // closed tickets are not carried over to the next day
    ArrayList<EmergencyTicket> openTickets = new ArrayList<>();
    for (EmergencyTicket ticket : tickets) {
        if (ticket.getEmergencyStatus() != EmergencyStatus.Closed) {
            openTickets.add(ticket);
        }
    }

    writeHospitals(hospitalPath);
    writeTickets(ticketPath);
    writeAmbulances(ambulancePath, openTickets);
}


// a comma, semicolon or line break inside a value would break the file when it is read back
private String toField(String s) {
    if (s == null) return "";
    return s.replaceAll("[,;\\r\\n]", " ").replaceAll("\\s+", " ").trim();
}
     // ---------------------------------------------------------
    
}
