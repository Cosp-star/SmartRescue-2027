import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;

import enums.EmergencyStatus;
import errors.StatusChangeException;

// For hospital staff: keep bed numbers up to date, see ambulances heading here, and admit patients.
public class HospitalVisual extends RoleVisual {
    private static final String[] INCOMING_COLUMNS =
            {"Ambulance", "Ticket", "Status", "Severity", "Type", "Patients", "Ambulance location"};

    private final JComboBox<String> hospitalBox = new JComboBox<>();
    private final ArrayList<Hospital> boxHospitals = new ArrayList<>(); // same order as the drop-down
    private boolean updatingBox = false;

    private final JLabel specialtyLabel = new JLabel();
    private final JLabel bedsLabel = new JLabel();
    private final JButton numbersButton = new JButton("Update numbers...");
    private final JTable incomingTable = createTable(INCOMING_COLUMNS);
    private final JButton admitButton = new JButton("Admit patients");

    public HospitalVisual(Management management) {
        super("Hospital Staff", management);

        hospitalBox.addActionListener(e -> {
            if (!updatingBox) {
                refresh();
            }
        });
        numbersButton.addActionListener(e -> updateNumbers());
        admitButton.addActionListener(e -> admitPatients());
        bedsLabel.setFont(bedsLabel.getFont().deriveFont(Font.BOLD, 14f));

        JPanel details = new JPanel(new GridLayout(2, 1, 0, 4));
        details.add(specialtyLabel);
        details.add(bedsLabel);
        JPanel detailsSection = section("Details", details);
        detailsSection.add(row(numbersButton), BorderLayout.SOUTH);

        JPanel incomingSection = section("Ambulances heading here", scroll(incomingTable, 680, 130));
        incomingSection.add(row(admitButton,
                new JLabel("Select an ambulance that is On scene, then admit its patients.")), BorderLayout.SOUTH);

        JPanel upper = new JPanel(new BorderLayout());
        upper.add(row(new JLabel("Hospital:"), hospitalBox), BorderLayout.NORTH);
        upper.add(detailsSection, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        content.add(upper, BorderLayout.NORTH);
        content.add(incomingSection, BorderLayout.CENTER);
        setContentPane(content);

        refresh();
        pack();
        setLocationByPlatform(true);
    }

    private Hospital selectedHospital() {
        int index = hospitalBox.getSelectedIndex();
        return (index >= 0 && index < boxHospitals.size()) ? boxHospitals.get(index) : null;
    }

    @Override
    protected void refresh() {
        // rebuild the drop-down (hospitals may have been added or removed), keeping the same one selected
        Hospital current = selectedHospital();
        updatingBox = true;
        hospitalBox.removeAllItems();
        boxHospitals.clear();
        for (Hospital h : management.getHospitals()) {
            boxHospitals.add(h);
            hospitalBox.addItem(h.getName());
        }
        int index = boxHospitals.indexOf(current);
        if (index == -1 && !boxHospitals.isEmpty()) {
            index = 0;
        }
        hospitalBox.setSelectedIndex(index);
        updatingBox = false;

        Hospital hospital = selectedHospital();
        numbersButton.setEnabled(hospital != null);
        ArrayList<Object[]> rows = new ArrayList<>();
        if (hospital == null) {
            specialtyLabel.setText("No hospitals in the system.");
            bedsLabel.setText(" ");
        } else {
            specialtyLabel.setText("Specialty: " + hospital.getMedicalSpecialty());
            bedsLabel.setText("Free beds: " + hospital.getAvailableBeds()
                    + "     Emergency capacity: " + hospital.getEmergencyCapacity());
            for (Ambulance a : incoming(hospital)) {
                EmergencyTicket t = a.getTicket();
                rows.add(new Object[] {
                        a.getID(), "Ticket " + t.getID(), t.getEmergencyStatus(), t.getSeverity(), t.getType(),
                        t.getNumOfPatients(), a.getLocation()});
            }
        }
        setRows(incomingTable, rows);
        admitButton.setEnabled(!rows.isEmpty());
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

    private void updateNumbers() {
        Hospital hospital = selectedHospital();
        if (hospital == null) {
            return;
        }
        JSpinner bedsSpinner = new JSpinner(new SpinnerNumberModel(Math.max(0, hospital.getAvailableBeds()), 0, Integer.MAX_VALUE, 1));
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(Math.max(0, hospital.getEmergencyCapacity()), 0, Integer.MAX_VALUE, 1));
        if (!showForm("Update " + hospital.getName(),
                form("Free beds:", bedsSpinner, "Emergency capacity:", capacitySpinner))) {
            return;
        }
        hospital.setAvailableBeds(spinnerValue(bedsSpinner));
        hospital.setEmergencyCapacity(spinnerValue(capacitySpinner));
        dataChanged();
    }

    // Patients arrive with an ambulance that is on scene. Admitting them uses beds,
    // marks the emergency Resolved and frees the ambulance. The operator closes the ticket afterwards.
    private void admitPatients() {
        Hospital hospital = selectedHospital();
        Ambulance ambulance = findAmbulance(selectedId(incomingTable));
        if (hospital == null || ambulance == null || ambulance.getTicket() == null) {
            showError("Select an ambulance in the table first.");
            return;
        }

        EmergencyTicket ticket = ambulance.getTicket();
        if (ticket.getEmergencyStatus() != EmergencyStatus.On_Scene) {
            showError("Ambulance " + ambulance.getID() + " hasn't reached the patients yet (status: "
                    + statusText(ticket.getEmergencyStatus()) + ").");
            return;
        }
        int patients = ticket.getNumOfPatients();
        if (patients > hospital.getAvailableBeds()) {
            showError("Not enough free beds: " + patients + " patient(s), " + hospital.getAvailableBeds() + " bed(s) free.");
            return;
        }

        try {
            management.changeEmergencyStatus(ticket, EmergencyStatus.Resolved);
        } catch (StatusChangeException e) {
            showError("Could not admit: " + e.getMessage());
            return;
        }
        hospital.setAvailableBeds(hospital.getAvailableBeds() - patients);
        ambulance.unassignTicket();
        ambulance.setAvalability(true);
        dataChanged();

        showInfo(patients + " patient(s) admitted from ambulance " + ambulance.getID()
                + ". Free beds left: " + hospital.getAvailableBeds() + ".");
    }
}
