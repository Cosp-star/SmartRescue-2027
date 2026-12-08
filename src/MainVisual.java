import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// The start window: pick a role to open its window. Several role windows can be open at once.
//
// Open the windows:      java MainVisual
// Or choose the files:   java MainVisual hospitals.csv tickets.csv ambulances.csv
// (java Main still runs the text menus.)
public class MainVisual extends JFrame {
    private final Management management;
    private final String hospitalPath;
    private final String ticketPath;
    private final String ambulancePath;

    public MainVisual(Management management, String hospitalPath, String ticketPath, String ambulancePath) {
        super("SmartRescue 2027");
        this.management = management;
        this.hospitalPath = hospitalPath;
        this.ticketPath = ticketPath;
        this.ambulancePath = ambulancePath;

        // closing this window exits the program, so ask first
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitWithoutSaving();
            }
        });

        JLabel title = new JLabel("SmartRescue 2027");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Smart City Emergency Response System");
        subtitle.setFont(subtitle.getFont().deriveFont(14f));
        subtitle.setForeground(new Color(0xFF, 0xDD, 0xDD));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setBackground(new Color(0xB7, 0x1C, 0x1C));
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        header.add(title);
        header.add(subtitle);

        JPanel roles = new JPanel(new GridLayout(2, 2, 12, 12));
        roles.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        roles.add(roleButton("Report an emergency", "For members of the public",
                () -> new ReporterVisual(this.management).setVisible(true)));
        roles.add(roleButton("Operator", "Management team",
                () -> new OperatorVisual(this.management, this.hospitalPath, this.ticketPath, this.ambulancePath).setVisible(true)));
        roles.add(roleButton("Ambulance team", "Assigned emergency and status",
                () -> new AmbulanceVisual(this.management).setVisible(true)));
        roles.add(roleButton("Hospital staff", "Beds and incoming patients",
                () -> new HospitalVisual(this.management).setVisible(true)));

        JLabel footer = new JLabel("Loaded " + management.getHospitals().size() + " hospitals, "
                + management.getTickets().size() + " tickets and " + management.getAmbulances().size()
                + " ambulances. The operator saves the data with \"End the day\".");
        footer.setForeground(Color.GRAY);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));

        JPanel content = new JPanel(new BorderLayout());
        content.add(header, BorderLayout.NORTH);
        content.add(roles, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }

    private JButton roleButton(String title, String description, Runnable openWindow) {
        JButton button = new JButton("<html><center><b>" + title + "</b><br><font color='#666666'>"
                + description + "</font></center></html>");
        button.setFont(button.getFont().deriveFont(15f));
        button.setPreferredSize(new Dimension(270, 80));
        button.addActionListener(e -> openWindow.run());
        return button;
    }

    private void exitWithoutSaving() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Exit without saving? Today's changes will be lost.\n"
                        + "To save them, the operator uses \"End the day\".",
                getTitle(), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        final String hospitalPath = args.length == 3 ? args[0] : "hospitals.csv";
        final String ticketPath = args.length == 3 ? args[1] : "tickets.csv";
        final String ambulancePath = args.length == 3 ? args[2] : "ambulances.csv";

        Management management = new Management(hospitalPath, ticketPath, ambulancePath);

        // Swing windows must be created on the event thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // keep Java's default look
            }
            new MainVisual(management, hospitalPath, ticketPath, ambulancePath).setVisible(true);
        });
    }
}
