package hotelhub.ui;

import hotelhub.exception.HotelException;
import hotelhub.notification.AuditLog;
import hotelhub.payment.PaymentGatewayRegistry;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingPolicyHolder;
import hotelhub.service.Report;
import hotelhub.service.ReportService;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ManagerMenu implements RoleMenu {

    private final PricingPolicyHolder pricing;
    private final List<PricingPolicy> policies;
    private final PaymentGatewayRegistry gateways;
    private final ReportService reports;
    private final AuditLog audit;
    private final AdjustableClock clock;
    private final ConsoleInput in;

    public ManagerMenu(PricingPolicyHolder pricing, List<PricingPolicy> policies, PaymentGatewayRegistry gateways,
                       ReportService reports, AuditLog audit, AdjustableClock clock, ConsoleInput in) {
        this.pricing = pricing;
        this.policies = List.copyOf(policies);
        this.gateways = gateways;
        this.reports = reports;
        this.audit = audit;
        this.clock = clock;
        this.in = in;
    }

    @Override
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("=== Manager (today " + clock.today() + ", pricing: " + pricing.get().name()
                    + ", payments: " + gateways.activeName() + ") ===");
            System.out.println(" 1) Switch pricing policy     2) Switch payment provider");
            System.out.println(" 3) Monthly report            4) Show audit log");
            System.out.println(" 5) Set today's date (demo)   0) Back");
            int choice = in.choice("> ");
            if (choice == 0) {
                return;
            }
            try {
                switch (choice) {
                    case 1 -> switchPolicy();
                    case 2 -> switchProvider();
                    case 3 -> monthlyReport();
                    case 4 -> audit.entries().forEach(e -> System.out.println("  " + e));
                    case 5 -> {
                        clock.setDate(in.date("New date"));
                        System.out.println("Today is now " + clock.today());
                    }
                    default -> System.out.println("Unknown option");
                }
            } catch (HotelException | IllegalArgumentException | UncheckedIOException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (DateTimeParseException e) {
                System.out.println("ERROR: invalid date format");
            }
        }
    }

    private void switchPolicy() {
        for (int i = 0; i < policies.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + policies.get(i).name());
        }
        int index = in.choice("Policy: ") - 1;
        if (index < 0 || index >= policies.size()) {
            System.out.println("Unknown policy");
            return;
        }
        pricing.switchTo(policies.get(index));
        audit.record("MANAGER switched pricing policy to " + pricing.get().name());
        System.out.println("Active pricing policy: " + pricing.get().name()
                + " (existing bookings keep their price)");
    }

    private void switchProvider() {
        System.out.println("  Available: " + gateways.names());
        gateways.switchTo(in.text("Provider name: "));
        audit.record("MANAGER switched payment provider to " + gateways.activeName());
        System.out.println("Active payment provider: " + gateways.activeName());
    }

    private void monthlyReport() {
        YearMonth month = in.month("Month");
        Report report = reports.monthlyReport(month);
        System.out.print(report.format());
        Path file = Path.of("report-" + month + ".txt");
        reports.export(report, file);
        System.out.println("Exported to " + file.toAbsolutePath());
    }
}
