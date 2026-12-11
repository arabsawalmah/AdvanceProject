package hotelhub.ui;

public class ConsoleApp {

    private final RoleMenu receptionist;
    private final RoleMenu housekeeping;
    private final RoleMenu manager;
    private final AcceptanceScenarioRunner scenarios;
    private final ConsoleInput in;

    public ConsoleApp(ReceptionistMenu receptionist, HousekeepingMenu housekeeping, ManagerMenu manager,
                      AcceptanceScenarioRunner scenarios, ConsoleInput in) {
        this.receptionist = receptionist;
        this.housekeeping = housekeeping;
        this.manager = manager;
        this.scenarios = scenarios;
        this.in = in;
    }

    public void run() {
        System.out.println("Welcome to HotelHub - Nablus Grand Hotel");
        while (true) {
            System.out.println();
            System.out.println("=== Main menu ===");
            System.out.println(" 1) Receptionist");
            System.out.println(" 2) Housekeeping");
            System.out.println(" 3) Manager");
            System.out.println(" 4) Run acceptance scenarios");
            System.out.println(" 0) Exit");
            switch (in.choice("> ")) {
                case 0 -> {
                    System.out.println("Goodbye.");
                    return;
                }
                case 1 -> receptionist.show();
                case 2 -> housekeeping.show();
                case 3 -> manager.show();
                case 4 -> scenarios.runAll();
                default -> System.out.println("Unknown option");
            }
        }
    }
}
