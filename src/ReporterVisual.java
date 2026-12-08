import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import enums.EmergencyStatus;

// For a member of the public: report an emergency and follow its progress.
public class ReporterVisual extends RoleVisual {
    private static final String[] TYPES = {"Accident", "Fire", "Cardiac", "Injury", "Other"};
    private static final String[] SEVERITIES = {"Low", "Medium", "High", "Critical"};

    private final JTextField locationField = new JTextField(22);
    private final JComboBox<String> typeBox = new JComboBox<>(TYPES);
    private final JComboBox<String> severityBox = new JComboBox<>(SEVERITIES);
    private final JSpinner patientsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

    private final JTextField reportNumberField = new JTextField(6);
    private final JLabel summaryLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel ambulanceLabel = new JLabel(" ");
    private int shownReportId = -1;

    public ReporterVisual(Management management) {
        super("Report an Emergency", management);
        typeBox.setEditable(true); // pick a type or type your own

        JButton sendButton = new JButton("Send report");
        sendButton.addActionListener(e -> sendReport());

        JPanel reportSection = section("Report a new emergency", form(
                "Where is it?", locationField,
                "What happened?", typeBox,
                "How serious is it?", severityBox,
                "People needing help:", patientsSpinner));
        reportSection.add(row(sendButton), BorderLayout.SOUTH);

        JButton checkButton = new JButton("Check");
        checkButton.addActionListener(e -> checkReport());
        reportNumberField.addActionListener(e -> checkReport()); // pressing Enter also checks

        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 14f));
        JPanel result = new JPanel(new GridLayout(3, 1, 0, 4));
        result.add(summaryLabel);
        result.add(statusLabel);
        result.add(ambulanceLabel);

        JPanel checkSection = section("Check on my report", result);
        checkSection.add(row(new JLabel("Report number:"), reportNumberField, checkButton), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(reportSection, BorderLayout.NORTH);
        content.add(checkSection, BorderLayout.CENTER);
        setContentPane(content);
        pack();
        setLocationByPlatform(true);
    }

    private void sendReport() {
        String location = locationField.getText().trim();
        String type = String.valueOf(typeBox.getEditor().getItem()).trim();
        if (location.isEmpty() || type.isEmpty()) {
            showError("Please say where the emergency is and what happened.");
            return;
        }
        String severity = (String) severityBox.getSelectedItem();
        int patients = spinnerValue(patientsSpinner);

        EmergencyTicket ticket = new EmergencyTicket(location, type, severity, patients);
        management.addTicket(ticket);

        // clear the form and show the new report below it
        locationField.setText("");
        patientsSpinner.setValue(1);
        reportNumberField.setText(String.valueOf(ticket.getID()));
        shownReportId = ticket.getID();
        dataChanged();

        showInfo("Thank you, help is being arranged.\nYour report number is " + ticket.getID()
                + ". Keep it to check on your report.");
    }

    private void checkReport() {
        int id;
        try {
            id = Integer.parseInt(reportNumberField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Please type your report number.");
            return;
        }
        if (findTicket(id) == null) {
            showError("There is no report with number " + id + ".");
            return;
        }
        shownReportId = id;
        refresh();
    }

    // Keeps the report shown here up to date while the other teams work on it.
    @Override
    protected void refresh() {
        EmergencyTicket ticket = findTicket(shownReportId);
        if (ticket == null) {
            summaryLabel.setText(" ");
            statusLabel.setText(" ");
            ambulanceLabel.setText(" ");
            return;
        }
        summaryLabel.setText("Report " + ticket.getID() + ": " + ticket.getType() + " at " + ticket.getLocation());
        statusLabel.setText(describe(ticket.getEmergencyStatus()));
        statusLabel.setForeground(statusColor(ticket.getEmergencyStatus()));

        Ambulance ambulance = ambulanceFor(ticket);
        ambulanceLabel.setText(ambulance == null ? " "
                : "Ambulance " + ambulance.getID() + " is assigned (last location: " + ambulance.getLocation() + ").");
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
