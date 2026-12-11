package hotelhub.ui;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Runs every Appendix A scenario and prints the actual result next to the expected one. */
public class AcceptanceScenarioRunner {

    private final List<Scenario> scenarios;

    public AcceptanceScenarioRunner(List<Scenario> scenarios) {
        this.scenarios = List.copyOf(scenarios);
    }

    /** @return true if every scenario passed */
    public boolean runAll() {
        System.out.println();
        System.out.println("=== Acceptance scenarios (Appendix A) ===");
        int passed = 0;
        for (Scenario s : scenarios) {
            String actual = runQuietly(s);
            boolean ok = s.expected().equals(actual);
            passed += ok ? 1 : 0;
            System.out.println((ok ? "[PASS] " : "[FAIL] ") + s.id());
            System.out.println("       expected: " + s.expected());
            System.out.println("       actual  : " + actual);
        }
        System.out.println();
        System.out.println("Result: " + passed + " / " + scenarios.size() + " scenarios passed");
        return passed == scenarios.size();
    }

    /** Hides e-mail / SMS / SDK console output while a scenario runs, so the table stays readable. */
    private static String runQuietly(Scenario s) {
        PrintStream original = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
        try {
            return s.run();
        } catch (RuntimeException e) {
            return "UNEXPECTED " + e.getClass().getSimpleName() + ": " + e.getMessage();
        } finally {
            System.setOut(original);
        }
    }
}
