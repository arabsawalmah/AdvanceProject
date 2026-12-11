package hotelhub.ui;

import hotelhub.exception.HotelException;
import hotelhub.service.HousekeepingService;

public class HousekeepingMenu implements RoleMenu {

    private final HousekeepingService housekeeping;
    private final ConsoleInput in;

    public HousekeepingMenu(HousekeepingService housekeeping, ConsoleInput in) {
        this.housekeeping = housekeeping;
        this.in = in;
    }

    @Override
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("=== Housekeeping ===");
            System.out.println(" 1) List tasks   2) Mark room cleaned   0) Back");
            int choice = in.choice("> ");
            if (choice == 0) {
                return;
            }
            try {
                switch (choice) {
                    case 1 -> listTasks();
                    case 2 -> {
                        String taskId = in.text("Task id: ");
                        housekeeping.markCleaned(taskId);
                        System.out.println("Task " + taskId + " completed; room is AVAILABLE again.");
                    }
                    default -> System.out.println("Unknown option");
                }
            } catch (HotelException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void listTasks() {
        if (housekeeping.listTasks().isEmpty()) {
            System.out.println("  No tasks.");
        }
        housekeeping.listTasks().forEach(t -> System.out.println("  " + t));
    }
}
