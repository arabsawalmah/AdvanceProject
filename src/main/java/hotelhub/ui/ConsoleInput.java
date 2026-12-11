package hotelhub.ui;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Scanner;

/** Small helper for reading console input. Returns "0" (= back / exit) when input ends. */
public class ConsoleInput {

    private static final String END = "0";

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String text(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            return END;
        }
        return scanner.nextLine().trim();
    }

    public int choice(String prompt) {
        String value = text(prompt);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public boolean yes(String prompt) {
        return text(prompt + " (y/n): ").toLowerCase().startsWith("y");
    }

    /** Format yyyy-MM-dd; throws DateTimeParseException on bad input. */
    public LocalDate date(String prompt) {
        return LocalDate.parse(text(prompt + " (yyyy-MM-dd): "));
    }

    /** Format yyyy-MM; throws DateTimeParseException on bad input. */
    public YearMonth month(String prompt) {
        return YearMonth.parse(text(prompt + " (yyyy-MM): "));
    }
}
