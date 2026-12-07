import java.util.Scanner;

// Starts the program: loads the day's files, then asks who is using the system.
//
// Run with the default files:   java Main
// Or choose the files:          java Main hospitals.csv tickets.csv ambulances.csv
public class Main extends RoleUI {
    private final ReporterUI reporter;
    private final OperatorUI operator;
    private final AmbulanceUI ambulanceTeam;
    private final HospitalUI hospitalStaff;

    public Main(Management management, Scanner scanner, String hospitalPath, String ticketPath, String ambulancePath) {
        super(management, scanner);
        reporter = new ReporterUI(management, scanner);
        operator = new OperatorUI(management, scanner, hospitalPath, ticketPath, ambulancePath);
        ambulanceTeam = new AmbulanceUI(management, scanner);
        hospitalStaff = new HospitalUI(management, scanner);
    }

    @Override
    public void run() {
        // the program ends when the operator ends the day, or someone exits without saving
        while (!operator.isDayEnded()) {
            System.out.println();
            System.out.println("===== Emergency Response System =====");
            System.out.println("Who are you?");
            System.out.println("1. Someone reporting an emergency");
            System.out.println("2. Operator (management team)");
            System.out.println("3. Ambulance team");
            System.out.println("4. Hospital staff");
            System.out.println("0. Exit without saving");

            switch (readInt("Choose: ", 0, 4)) {
                case 1: reporter.run(); break;
                case 2: operator.run(); break;
                case 3: ambulanceTeam.run(); break;
                case 4: hospitalStaff.run(); break;
                case 0:
                    if (readYesNo("Today's changes will be lost. Exit anyway?")) {
                        return;
                    }
                    break;
            }
        }
    }

    public static void main(String[] args) {
        String hospitalPath = "hospitals.csv";
        String ticketPath = "tickets.csv";
        String ambulancePath = "ambulances.csv";
        if (args.length == 3) {
            hospitalPath = args[0];
            ticketPath = args[1];
            ambulancePath = args[2];
        }

        Management management = new Management(hospitalPath, ticketPath, ambulancePath);
        Scanner scanner = new Scanner(System.in);

        new Main(management, scanner, hospitalPath, ticketPath, ambulancePath).run();
    }
}
