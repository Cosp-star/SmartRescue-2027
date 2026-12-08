import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import enums.EmergencyStatus;

// Shared code for the four role windows: dialogs, tables, lookups,
// and keeping every open window up to date when one of them changes the data.
public abstract class RoleVisual extends JFrame {
    protected static final String[] TICKET_COLUMNS =
            {"ID", "Status", "Severity", "Type", "Patients", "Ambulance", "Location", "Reported"};
    protected static final String[] AMBULANCE_COLUMNS =
            {"ID", "Status", "Location", "Ticket", "Hospitals"};
    protected static final String[] HOSPITAL_COLUMNS =
            {"ID", "Name", "Free beds", "Emergency capacity", "Specialty"};

    // every role window that is open, so a change made in one shows up in all of them
    private static final ArrayList<RoleVisual> openWindows = new ArrayList<>();

    protected final Management management;

    public RoleVisual(String title, Management management) {
        super(title);
        this.management = management;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        openWindows.add(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                openWindows.remove(RoleVisual.this);
            }
        });
    }

    // Reads the data from management again and updates what this window shows.
    protected abstract void refresh();

    // Call after changing any data, so every open window shows the change.
    protected void dataChanged() {
        for (RoleVisual window : new ArrayList<>(openWindows)) {
            window.refresh();
        }
    }

    // Dialogs -------------------------------------------------

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, getTitle(), JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, getTitle(), JOptionPane.WARNING_MESSAGE);
    }

    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, getTitle(), JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    // Shows a drop-down list in a dialog. Returns the index chosen, or -1 if cancelled.
    protected int choose(String message, String[] options, int defaultIndex) {
        Object picked = JOptionPane.showInputDialog(this, message, getTitle(),
                JOptionPane.QUESTION_MESSAGE, null, options, options[defaultIndex]);
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(picked)) {
                return i;
            }
        }
        return -1;
    }

    // Shows a form in a dialog. Returns true if the user pressed OK.
    protected boolean showForm(String title, JComponent form) {
        return JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    // Layout --------------------------------------------------

    // A two-column form: label, field, label, field, ...
    protected JPanel form(Object... labelsAndFields) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i + 1 < labelsAndFields.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            panel.add(new JLabel(labelsAndFields[i].toString()), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add((Component) labelsAndFields[i + 1], c);
        }
        return panel;
    }

    // Components side by side, from the left.
    protected JPanel row(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (Component component : components) {
            panel.add(component);
        }
        return panel;
    }

    // A box with a title around the content. More can be added at NORTH or SOUTH.
    protected JPanel section(String title, Component content) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    protected JLabel bold(JLabel label, float size) {
        label.setFont(label.getFont().deriveFont(Font.BOLD, size));
        return label;
    }

    // Reads a number spinner, including a value the user typed but didn't confirm with Enter.
    protected int spinnerValue(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException e) {
            // not a valid number: keep the last valid value
        }
        return (Integer) spinner.getValue();
    }

    // Tables --------------------------------------------------

    // A table the user can select and sort (by clicking a column header) but not edit.
    // Column 0 must hold the record's ID.
    protected JTable createTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            // lets the table sort numbers as numbers and colour the statuses
            @Override
            public Class<?> getColumnClass(int column) {
                for (int row = 0; row < getRowCount(); row++) {
                    Object value = getValueAt(row, column);
                    if (value != null) {
                        return value.getClass();
                    }
                }
                return Object.class;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);

        DefaultTableCellRenderer leftAligned = new DefaultTableCellRenderer();
        leftAligned.setHorizontalAlignment(SwingConstants.LEFT);
        table.setDefaultRenderer(Integer.class, leftAligned);
        table.setDefaultRenderer(EmergencyStatus.class, new StatusRenderer());

        // short values get narrow columns, so names and locations have room
        for (int i = 0; i < columns.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(columnWidth(columns[i]));
        }
        return table;
    }

    private int columnWidth(String column) {
        switch (column) {
            case "ID":         return 45;
            case "Patients":   return 70;
            case "Free beds":  return 80;
            case "Ticket":     return 80;
            case "Ambulance":  return 90;
            case "Severity":   return 80;
            case "Status":     return 100;
            case "Type":       return 110;
            default:           return 170;
        }
    }

    protected JScrollPane scroll(JTable table, int width, int height) {
        table.setPreferredScrollableViewportSize(new Dimension(width, height));
        return new JScrollPane(table);
    }

    // Replaces the rows of a table, keeping the same record selected if it's still there.
    protected void setRows(JTable table, ArrayList<Object[]> rows) {
        int selected = selectedId(table);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
        for (int i = 0; i < table.getRowCount(); i++) {
            if (Integer.valueOf(selected).equals(table.getValueAt(i, 0))) {
                table.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    // The ID in the selected row, or -1 if no row is selected.
    protected int selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        Object value = table.getValueAt(row, 0);
        return (value instanceof Integer) ? (Integer) value : -1;
    }

    protected Object[] ticketRow(EmergencyTicket t) {
        Ambulance a = ambulanceFor(t);
        return new Object[] {
                t.getID(), t.getEmergencyStatus(), t.getSeverity(), t.getType(), t.getNumOfPatients(),
                a == null ? "-" : "Ambulance " + a.getID(), t.getLocation(), reportedAt(t)};
    }

    protected Object[] ambulanceRow(Ambulance a) {
        return new Object[] {
                a.getID(), a.getAvalability() ? "Available" : "Busy", a.getLocation(),
                a.getTicket() == null ? "-" : "Ticket " + a.getTicket().getID(), hospitalNames(a)};
    }

    protected Object[] hospitalRow(Hospital h) {
        return new Object[] {
                h.getID(), h.getName(), h.getAvailableBeds(), h.getEmergencyCapacity(), h.getMedicalSpecialty()};
    }

    // Lookups -------------------------------------------------

    protected EmergencyTicket findTicket(int id) {
        for (EmergencyTicket t : management.getTickets()) {
            if (t.getID() == id) {
                return t;
            }
        }
        return null;
    }

    protected Ambulance findAmbulance(int id) {
        for (Ambulance a : management.getAmbulances()) {
            if (a.getID() == id) {
                return a;
            }
        }
        return null;
    }

    protected Hospital findHospital(int id) {
        for (Hospital h : management.getHospitals()) {
            if (h.getID() == id) {
                return h;
            }
        }
        return null;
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

    protected String hospitalNames(Ambulance a) {
        ArrayList<String> names = new ArrayList<>();
        if (a.getHospitals() != null) {
            for (Hospital h : a.getHospitals()) {
                names.add(h.getName());
            }
        }
        return names.isEmpty() ? "-" : String.join(", ", names);
    }

    protected String reportedAt(EmergencyTicket t) {
        return String.format("%tF %tR", t.getDate(), t.getTime());
    }

    // Statuses ------------------------------------------------

    protected static String statusText(EmergencyStatus status) {
        return status.toString().replace('_', ' ');
    }

    protected static Color statusColor(EmergencyStatus status) {
        switch (status) {
            case Reported:   return new Color(0xC2, 0x5B, 0x00); // orange
            case Verified:   return new Color(0x1F, 0x5F, 0xBF); // blue
            case Responding: return new Color(0x7B, 0x3F, 0xB5); // purple
            case On_Scene:   return new Color(0x00, 0x7C, 0x7C); // teal
            case Resolved:   return new Color(0x2E, 0x7D, 0x32); // green
            default:         return Color.GRAY;                  // closed
        }
    }

    // Shows a status in its colour, in bold.
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value instanceof EmergencyStatus) {
                EmergencyStatus status = (EmergencyStatus) value;
                setText(statusText(status));
                if (!isSelected) {
                    setForeground(statusColor(status));
                }
            }
            setFont(getFont().deriveFont(Font.BOLD));
            return this;
        }
    }
}
