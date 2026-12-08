import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

import enums.EmergencyStatus;
import errors.StatusChangeException;

// For an ambulance team: see the assigned emergency, report progress and update the location.
public class AmbulanceVisual extends RoleVisual {
    private final JComboBox<String> ambulanceBox = new JComboBox<>();
    private final ArrayList<Ambulance> boxAmbulances = new ArrayList<>(); // same order as the drop-down
    private boolean updatingBox = false;
    private Ambulance shownInLocationField = null;

    private final JLabel availabilityLabel = new JLabel();
    private final JLabel ticketLabel = new JLabel();
    private final JLabel detailsLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private final JButton respondingButton = new JButton("Responding (on the way)");
    private final JButton onSceneButton = new JButton("On scene (arrived)");
    private final JTextField locationField = new JTextField(22);
    private final JButton locationButton = new JButton("Update location");
    private final JTable hospitalTable = createTable(HOSPITAL_COLUMNS);

    public AmbulanceVisual(Management management) {
        super("Ambulance Team", management);

        ambulanceBox.addActionListener(e -> {
            if (!updatingBox) {
                refresh();
            }
        });
        respondingButton.addActionListener(e -> setStatus(EmergencyStatus.Responding));
        onSceneButton.addActionListener(e -> setStatus(EmergencyStatus.On_Scene));
        locationButton.addActionListener(e -> updateLocation());
        locationField.addActionListener(e -> updateLocation()); // pressing Enter also saves

        availabilityLabel.setFont(availabilityLabel.getFont().deriveFont(Font.BOLD));
        bold(ticketLabel, 15f);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 14f));

        JPanel emergencyInfo = new JPanel(new GridLayout(3, 1, 0, 4));
        emergencyInfo.add(ticketLabel);
        emergencyInfo.add(detailsLabel);
        emergencyInfo.add(statusLabel);
        JPanel emergencySection = section("Current emergency", emergencyInfo);
        emergencySection.add(row(respondingButton, onSceneButton), BorderLayout.SOUTH);

        JPanel locationSection = section("My location", row(locationField, locationButton));

        JPanel upper = new JPanel();
        upper.setLayout(new BoxLayout(upper, BoxLayout.Y_AXIS));
        upper.add(row(new JLabel("Ambulance:"), ambulanceBox, availabilityLabel));
        upper.add(emergencySection);
        upper.add(locationSection);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        content.add(upper, BorderLayout.NORTH);
        content.add(section("Hospitals I can take patients to", scroll(hospitalTable, 600, 110)), BorderLayout.CENTER);
        setContentPane(content);

        refresh();
        pack();
        setLocationByPlatform(true);
    }

    private Ambulance selectedAmbulance() {
        int index = ambulanceBox.getSelectedIndex();
        return (index >= 0 && index < boxAmbulances.size()) ? boxAmbulances.get(index) : null;
    }

    @Override
    protected void refresh() {
        // rebuild the drop-down (ambulances may have been added, removed or moved), keeping the same one selected
        Ambulance current = selectedAmbulance();
        updatingBox = true;
        ambulanceBox.removeAllItems();
        boxAmbulances.clear();
        for (Ambulance a : management.getAmbulances()) {
            boxAmbulances.add(a);
            ambulanceBox.addItem("Ambulance " + a.getID() + " - " + a.getLocation());
        }
        int index = boxAmbulances.indexOf(current);
        if (index == -1 && !boxAmbulances.isEmpty()) {
            index = 0;
        }
        ambulanceBox.setSelectedIndex(index);
        updatingBox = false;

        Ambulance ambulance = selectedAmbulance();
        locationField.setEnabled(ambulance != null);
        locationButton.setEnabled(ambulance != null);
        if (ambulance == null) {
            availabilityLabel.setText("No ambulances in the system.");
            showNoEmergency();
            setRows(hospitalTable, new ArrayList<Object[]>());
            return;
        }

        availabilityLabel.setText(ambulance.getAvalability() ? "Available" : "Busy");
        availabilityLabel.setForeground(ambulance.getAvalability() ? new Color(0x2E, 0x7D, 0x32) : new Color(0xB7, 0x1C, 0x1C));

        // only fill the location field when switching ambulance, so typing isn't overwritten
        if (ambulance != shownInLocationField) {
            locationField.setText(ambulance.getLocation());
            shownInLocationField = ambulance;
        }

        EmergencyTicket ticket = ambulance.getTicket();
        if (ticket == null) {
            showNoEmergency();
        } else {
            EmergencyStatus status = ticket.getEmergencyStatus();
            ticketLabel.setText("Ticket " + ticket.getID() + ": " + ticket.getType() + " at " + ticket.getLocation());
            detailsLabel.setText("Severity: " + ticket.getSeverity() + "     Patients: " + ticket.getNumOfPatients()
                    + "     Reported: " + reportedAt(ticket));
            statusLabel.setText("Status: " + statusText(status));
            statusLabel.setForeground(statusColor(status));
            boolean notStarted = status == EmergencyStatus.Reported || status == EmergencyStatus.Verified;
            respondingButton.setEnabled(notStarted);
            onSceneButton.setEnabled(notStarted || status == EmergencyStatus.Responding);
        }

        ArrayList<Object[]> rows = new ArrayList<>();
        if (ambulance.getHospitals() != null) {
            for (Hospital h : ambulance.getHospitals()) {
                rows.add(hospitalRow(h));
            }
        }
        setRows(hospitalTable, rows);
    }

    private void showNoEmergency() {
        ticketLabel.setText("No emergency assigned");
        detailsLabel.setText("The operator will assign one.");
        statusLabel.setText(" ");
        respondingButton.setEnabled(false);
        onSceneButton.setEnabled(false);
    }

    private void setStatus(EmergencyStatus status) {
        Ambulance ambulance = selectedAmbulance();
        if (ambulance == null || ambulance.getTicket() == null) {
            showError("This ambulance has no emergency assigned.");
            return;
        }
        try {
            ambulance.changeEmergencyStatus(status);
            dataChanged();
        } catch (StatusChangeException e) {
            showError("Not changed: " + e.getMessage());
        }
    }

    private void updateLocation() {
        Ambulance ambulance = selectedAmbulance();
        String location = locationField.getText().trim();
        if (ambulance == null) {
            return;
        }
        if (location.isEmpty()) {
            showError("Please enter the location.");
            return;
        }
        ambulance.setLocation(location);
        dataChanged();
    }
}
