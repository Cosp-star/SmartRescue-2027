import java.awt.BorderLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import enums.EmergencyStatus;
import errors.StatusChangeException;

// For the management team (operator): tickets, ambulances and hospitals in tabs, and ending the day.
public class OperatorVisual extends RoleVisual {
    private final String hospitalPath;
    private final String ticketPath;
    private final String ambulancePath;

    private final JTabbedPane tabs = new JTabbedPane();
    private final JTable ticketTable = createTable(TICKET_COLUMNS);
    private final JTable ambulanceTable = createTable(AMBULANCE_COLUMNS);
    private final JTable hospitalTable = createTable(HOSPITAL_COLUMNS);
    private final JCheckBox showClosedBox = new JCheckBox("Show closed tickets");

    public OperatorVisual(Management management, String hospitalPath, String ticketPath, String ambulancePath) {
        super("Operator - Management Team", management);
        this.hospitalPath = hospitalPath;
        this.ticketPath = ticketPath;
        this.ambulancePath = ambulancePath;

        tabs.addTab("Tickets", ticketsTab());
        tabs.addTab("Ambulances", ambulancesTab());
        tabs.addTab("Hospitals", hospitalsTab());

        JButton endDayButton = new JButton("End the day");
        endDayButton.addActionListener(e -> endDay());

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));
        top.add(bold(new JLabel("Operator"), 18f), BorderLayout.WEST);
        top.add(endDayButton, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        content.add(top, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);
        setContentPane(content);

        refresh();
        setSize(1050, 560);
        setLocationByPlatform(true);
    }

    @Override
    protected void refresh() {
        ArrayList<Object[]> rows = new ArrayList<>();
        int active = 0;
        for (EmergencyTicket t : management.getTickets()) {
            boolean closed = t.getEmergencyStatus() == EmergencyStatus.Closed;
            if (!closed) {
                active++;
            }
            if (!closed || showClosedBox.isSelected()) {
                rows.add(ticketRow(t));
            }
        }
        setRows(ticketTable, rows);

        rows = new ArrayList<>();
        int available = 0;
        for (Ambulance a : management.getAmbulances()) {
            rows.add(ambulanceRow(a));
            if (a.getAvalability()) {
                available++;
            }
        }
        setRows(ambulanceTable, rows);

        rows = new ArrayList<>();
        for (Hospital h : management.getHospitals()) {
            rows.add(hospitalRow(h));
        }
        setRows(hospitalTable, rows);

        tabs.setTitleAt(0, "Tickets (" + active + " active)");
        tabs.setTitleAt(1, "Ambulances (" + available + " available)");
        tabs.setTitleAt(2, "Hospitals (" + management.getHospitals().size() + ")");
    }

    // Tickets tab ---------------------------------------------

    private JPanel ticketsTab() {
        JButton verifyButton = new JButton("Verify");
        verifyButton.addActionListener(e -> verifyTicket());
        JButton assignButton = new JButton("Assign ambulance...");
        assignButton.addActionListener(e -> assignAmbulance());
        JButton statusButton = new JButton("Change status...");
        statusButton.addActionListener(e -> changeStatus());
        JButton removeButton = new JButton("Remove");
        removeButton.addActionListener(e -> removeTicket());
        showClosedBox.addActionListener(e -> refresh());

        JPanel bar = new JPanel(new BorderLayout());
        bar.add(row(verifyButton, assignButton, statusButton, removeButton), BorderLayout.WEST);
        bar.add(row(showClosedBox), BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(bar, BorderLayout.NORTH);
        panel.add(new JScrollPane(ticketTable), BorderLayout.CENTER);
        return panel;
    }

    private EmergencyTicket selectedTicket() {
        EmergencyTicket ticket = findTicket(selectedId(ticketTable));
        if (ticket == null) {
            showError("Select a ticket in the table first.");
        }
        return ticket;
    }

    private void verifyTicket() {
        EmergencyTicket ticket = selectedTicket();
        if (ticket == null) {
            return;
        }
        if (ticket.getEmergencyStatus() != EmergencyStatus.Reported) {
            showError("Ticket " + ticket.getID() + " is already " + statusText(ticket.getEmergencyStatus())
                    + ". Only Reported tickets can be verified.");
            return;
        }

        int closedBefore = countClosed();
        management.verifyTicket(ticket.getID());
        int duplicatesClosed = countClosed() - closedBefore;

        try {
            management.changeEmergencyStatus(ticket, EmergencyStatus.Verified);
            dataChanged();
            showInfo("Ticket " + ticket.getID() + " verified. Duplicates closed: " + duplicatesClosed + ".");
        } catch (StatusChangeException e) {
            dataChanged();
            showError("Not verified: " + e.getMessage());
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
        EmergencyTicket ticket = selectedTicket();
        if (ticket == null) {
            return;
        }
        Ambulance current = ambulanceFor(ticket);
        if (current != null) {
            showError("Ticket " + ticket.getID() + " already has ambulance " + current.getID() + ".");
            return;
        }
        if (ticket.getEmergencyStatus() == EmergencyStatus.Resolved || ticket.getEmergencyStatus() == EmergencyStatus.Closed) {
            showError("Ticket " + ticket.getID() + " is already " + statusText(ticket.getEmergencyStatus()) + ".");
            return;
        }
        if (ticket.getEmergencyStatus() == EmergencyStatus.Reported
                && !confirm("Ticket " + ticket.getID() + " hasn't been verified yet. Assign an ambulance anyway?")) {
            return;
        }

        ArrayList<Ambulance> available = management.identifyAvailableAmbulances();
        if (available.isEmpty()) {
            showError("No ambulances are available right now.");
            return;
        }
        String[] options = new String[available.size()];
        for (int i = 0; i < options.length; i++) {
            Ambulance a = available.get(i);
            options[i] = "Ambulance " + a.getID() + " - " + a.getLocation() + " (" + hospitalNames(a) + ")";
        }
        int choice = choose("Send which ambulance to ticket " + ticket.getID() + " at " + ticket.getLocation() + "?",
                options, 0);
        if (choice == -1) {
            return;
        }

        Ambulance ambulance = available.get(choice);
        try {
            management.assignTicketToAmbulance(ambulance.getID(), ticket);
            dataChanged();
            showInfo("Ambulance " + ambulance.getID() + " is now assigned to ticket " + ticket.getID() + ".");
        } catch (Exception e) {
            // assignTicketToAmbulance throws when the ambulance is already busy
            showError("Not assigned: " + e.getMessage());
        }
    }

    private void changeStatus() {
        EmergencyTicket ticket = selectedTicket();
        if (ticket == null) {
            return;
        }
        EmergencyStatus[] statuses = EmergencyStatus.values();
        String[] options = new String[statuses.length];
        for (int i = 0; i < statuses.length; i++) {
            options[i] = statusText(statuses[i]);
        }
        // suggest the next status
        int next = Math.min(ticket.getEmergencyStatus().ordinal() + 1, statuses.length - 1);
        int choice = choose("Ticket " + ticket.getID() + " is " + statusText(ticket.getEmergencyStatus())
                + ". Change it to:", options, next);
        if (choice == -1) {
            return;
        }

        try {
            management.changeEmergencyStatus(ticket, statuses[choice]);
            dataChanged();
        } catch (StatusChangeException e) {
            showError("Not changed: " + e.getMessage());
        }
    }

    private void removeTicket() {
        EmergencyTicket ticket = selectedTicket();
        if (ticket == null || !confirm("Remove ticket " + ticket.getID() + " (" + ticket.getType()
                + " at " + ticket.getLocation() + ")?")) {
            return;
        }
        // free the ambulance that was working on it
        Ambulance ambulance = ambulanceFor(ticket);
        if (ambulance != null) {
            ambulance.unassignTicket();
            ambulance.setAvalability(true);
        }
        management.removeTicket(ticket.getID());
        dataChanged();
    }

    // Ambulances tab ------------------------------------------

    private JPanel ambulancesTab() {
        JButton addButton = new JButton("Add ambulance...");
        addButton.addActionListener(e -> addAmbulance());
        JButton removeButton = new JButton("Remove");
        removeButton.addActionListener(e -> removeAmbulance());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(row(addButton, removeButton), BorderLayout.NORTH);
        panel.add(new JScrollPane(ambulanceTable), BorderLayout.CENTER);
        return panel;
    }

    private void addAmbulance() {
        ArrayList<Hospital> hospitals = management.getHospitals();
        String[] names = new String[hospitals.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = hospitals.get(i).getName();
        }
        JTextField locationField = new JTextField(20);
        JList<String> hospitalList = new JList<>(names);
        hospitalList.setVisibleRowCount(6);
        JPanel form = form(
                "Location:", locationField,
                "Hospitals it can use:", new JScrollPane(hospitalList),
                "", new JLabel("Hold Ctrl to pick more than one."));

        while (true) {
            if (!showForm("Add an ambulance", form)) {
                return;
            }
            String location = locationField.getText().trim();
            if (location.isEmpty()) {
                showError("Please enter where the ambulance is.");
                continue;
            }

            ArrayList<Hospital> chosen = new ArrayList<>();
            for (int index : hospitalList.getSelectedIndices()) {
                chosen.add(hospitals.get(index));
            }
            Ambulance ambulance = new Ambulance(true, chosen, location, null);
            management.addAmbulance(ambulance);
            dataChanged();
            showInfo("Ambulance added with ID " + ambulance.getID() + ".");
            return;
        }
    }

    private void removeAmbulance() {
        Ambulance ambulance = findAmbulance(selectedId(ambulanceTable));
        if (ambulance == null) {
            showError("Select an ambulance in the table first.");
            return;
        }
        String question = ambulance.getTicket() == null
                ? "Remove ambulance " + ambulance.getID() + "?"
                : "Ambulance " + ambulance.getID() + " is working on ticket " + ambulance.getTicket().getID()
                        + ". Remove it anyway?";
        if (!confirm(question)) {
            return;
        }
        management.removeAmbulance(ambulance.getID());
        dataChanged();
    }

    // Hospitals tab -------------------------------------------

    private JPanel hospitalsTab() {
        JButton addButton = new JButton("Add hospital...");
        addButton.addActionListener(e -> addHospital());
        JButton removeButton = new JButton("Remove");
        removeButton.addActionListener(e -> removeHospital());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(row(addButton, removeButton), BorderLayout.NORTH);
        panel.add(new JScrollPane(hospitalTable), BorderLayout.CENTER);
        return panel;
    }

    private void addHospital() {
        JTextField nameField = new JTextField(20);
        JSpinner bedsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
        JTextField specialtyField = new JTextField(20);
        JPanel form = form(
                "Name:", nameField,
                "Free beds:", bedsSpinner,
                "Emergency capacity:", capacitySpinner,
                "Specialty:", specialtyField);

        while (true) {
            if (!showForm("Add a hospital", form)) {
                return;
            }
            String name = nameField.getText().trim();
            String specialty = specialtyField.getText().trim();
            if (name.isEmpty() || specialty.isEmpty()) {
                showError("Please fill in the name and the specialty.");
                continue;
            }
            // ambulances find their hospitals by name when the files are read, so names must be unique
            if (hospitalNamed(name) != null) {
                showError("There is already a hospital called " + name + ".");
                continue;
            }

            Hospital hospital = new Hospital(name, spinnerValue(bedsSpinner), spinnerValue(capacitySpinner), specialty);
            management.addHospital(hospital);
            dataChanged();
            showInfo("Hospital added with ID " + hospital.getID() + ".");
            return;
        }
    }

    private Hospital hospitalNamed(String name) {
        for (Hospital h : management.getHospitals()) {
            if (h.getName().equalsIgnoreCase(name)) {
                return h;
            }
        }
        return null;
    }

    private void removeHospital() {
        Hospital hospital = findHospital(selectedId(hospitalTable));
        if (hospital == null) {
            showError("Select a hospital in the table first.");
            return;
        }
        if (!confirm("Remove " + hospital.getName() + "?")) {
            return;
        }
        // ambulances should stop taking patients there
        for (Ambulance a : management.getAmbulances()) {
            if (a.getHospitals() != null) {
                a.getHospitals().remove(hospital);
            }
        }
        management.removeHospital(hospital.getID());
        dataChanged();
    }

    // End of day ----------------------------------------------

    private void endDay() {
        if (!confirm("Export today's data and close SmartRescue?")) {
            return;
        }
        management.outputLogs(hospitalPath, ticketPath, ambulancePath);
        showInfo("Saved to " + hospitalPath + ", " + ticketPath + " and " + ambulancePath + ".");
        System.exit(0);
    }
}
