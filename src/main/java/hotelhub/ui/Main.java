package hotelhub.ui;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import hotelhub.command.CommandHistory;
import hotelhub.event.BookingEventPublisher;
import hotelhub.factory.DoubleRoomFactory;
import hotelhub.factory.RoomFactoryRegistry;
import hotelhub.factory.RoomLoader;
import hotelhub.factory.SingleRoomFactory;
import hotelhub.factory.SuiteRoomFactory;
import hotelhub.model.MembershipLevel;
import hotelhub.notification.AuditLog;
import hotelhub.notification.AuditLogListener;
import hotelhub.notification.ConsoleEmailSender;
import hotelhub.notification.ConsoleSmsSender;
import hotelhub.notification.EmailNotifier;
import hotelhub.notification.HousekeepingListener;
import hotelhub.notification.SmsNotifier;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.PaymentGatewayRegistry;
import hotelhub.pricing.FullRefundPolicy;
import hotelhub.pricing.LongStayAdjustment;
import hotelhub.pricing.MembershipAdjustment;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingPolicyHolder;
import hotelhub.pricing.RamadanOfferPolicy;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.pricing.SummerSeasonAdjustment;
import hotelhub.pricing.TimeBasedRefundPolicy;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.repository.InMemoryGuestRepository;
import hotelhub.repository.InMemoryHousekeepingTaskRepository;
import hotelhub.repository.InMemoryRoomRepository;
import hotelhub.service.BookingService;
import hotelhub.service.GuestService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.PaymentService;
import hotelhub.service.PriceCalculatorFactory;
import hotelhub.service.PricingService;
import hotelhub.service.RefundService;
import hotelhub.service.ReportService;
import hotelhub.service.TextFileReportExporter;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Scanner;
import java.util.function.Supplier;

/**
 * «composition root»: the only place that creates concrete infrastructure objects
 * and wires everything together through constructors.
 *
 * Run with no arguments for the console menu, or with --scenarios to run Appendix A and exit.
 */
public final class Main {

    private static final Path CONFIG_FILE = Path.of("hotelhub.properties");
    private static final LocalDate SCENARIO_START = LocalDate.of(2026, 2, 1);

    private Main() {
    }

    public static void main(String[] args) {
        Properties config = loadConfig();
        String provider = config.getProperty("payment.provider", "PayFast");
        Path roomsFile = Path.of(config.getProperty("rooms.file", "rooms.txt"));

        Supplier<HotelSystem> scenarioHotels = () -> build(new AdjustableClock(SCENARIO_START), provider, roomsFile);
        AcceptanceScenarioRunner runner = new AcceptanceScenarioRunner(AcceptanceScenarios.all(scenarioHotels));
        if (args.length > 0 && args[0].equals("--scenarios")) {
            System.exit(runner.runAll() ? 0 : 1);
        }

        AdjustableClock clock = new AdjustableClock(LocalDate.now(Clock.systemDefaultZone()));
        HotelSystem hotel = build(clock, provider, roomsFile);
        ConsoleInput in = new ConsoleInput(new Scanner(System.in));

        ReceptionistMenu receptionist = new ReceptionistMenu(hotel.bookings(), hotel.guests(), hotel.history(),
                hotel.audit(), clock, in);
        HousekeepingMenu housekeeping = new HousekeepingMenu(hotel.housekeeping(), in);
        ManagerMenu manager = new ManagerMenu(hotel.pricingPolicies(),
                List.of(hotel.standardPolicy(), hotel.ramadanPolicy()), hotel.gateways(), hotel.reports(),
                hotel.audit(), clock, in);
        new ConsoleApp(receptionist, housekeeping, manager, runner, in).run();
    }

    /** Builds one complete, independent hotel. */
    static HotelSystem build(AdjustableClock clock, String provider, Path roomsFile) {
        // repositories
        InMemoryRoomRepository roomRepo = new InMemoryRoomRepository();
        InMemoryBookingRepository bookingRepo = new InMemoryBookingRepository();
        InMemoryGuestRepository guestRepo = new InMemoryGuestRepository();
        InMemoryHousekeepingTaskRepository taskRepo = new InMemoryHousekeepingTaskRepository();

        // rooms (Factory Method) - a new room type is one more register(...) line here
        RoomFactoryRegistry factories = new RoomFactoryRegistry();
        factories.register(new SingleRoomFactory());
        factories.register(new DoubleRoomFactory());
        factories.register(new SuiteRoomFactory());
        new RoomLoader(factories, roomRepo).loadFrom(roomsFile);

        // pricing (Strategy + Decorator)
        PricingPolicy standard = new StandardPricingPolicy(List.of(
                new SummerSeasonAdjustment(), new LongStayAdjustment(), new MembershipAdjustment()));
        PricingPolicy ramadan = new RamadanOfferPolicy();
        PricingPolicyHolder policyHolder = new PricingPolicyHolder(standard);
        PricingService pricing = new PricingService(policyHolder);

        // payments (Adapter) - provider chosen by configuration
        PaymentGatewayRegistry gateways = new PaymentGatewayRegistry();
        gateways.register(new PayFastAdapter(new PayFastClient()));
        gateways.register(new GlobalPayAdapter(new GlobalPayGateway()));
        gateways.switchTo(provider);
        PaymentService payments = new PaymentService(gateways);

        // refunds (Strategy)
        RefundService refunds = new RefundService(Map.of(MembershipLevel.GOLD, new FullRefundPolicy()),
                new TimeBasedRefundPolicy(), clock);

        // notifications (Observer)
        AuditLog audit = new AuditLog();
        ConsoleEmailSender emails = new ConsoleEmailSender();
        ConsoleSmsSender sms = new ConsoleSmsSender();
        HousekeepingService housekeeping = new HousekeepingService(taskRepo, roomRepo, clock);
        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new AuditLogListener(audit));
        publisher.subscribe(new EmailNotifier(emails));
        publisher.subscribe(new SmsNotifier(sms));
        publisher.subscribe(new HousekeepingListener(housekeeping));

        // services
        BookingService bookings = new BookingService(bookingRepo, roomRepo, pricing, new PriceCalculatorFactory(),
                payments, refunds, publisher, clock);
        GuestService guests = new GuestService(guestRepo);
        ReportService reports = new ReportService(bookingRepo, roomRepo, new TextFileReportExporter());
        CommandHistory history = new CommandHistory(audit);

        return new HotelSystem(clock, bookings, guests, housekeeping, reports, policyHolder, standard, ramadan,
                gateways, history, audit, emails, sms);
    }

    private static Properties loadConfig() {
        Properties config = new Properties();
        if (Files.exists(CONFIG_FILE)) {
            try (InputStream inStream = Files.newInputStream(CONFIG_FILE)) {
                config.load(inStream);
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot read " + CONFIG_FILE, e);
            }
        }
        return config;
    }
}
