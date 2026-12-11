package hotelhub.ui;

import hotelhub.model.Booking.BookingBuilder;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CreateBookingCommand;
import hotelhub.exception.HotelException;
import hotelhub.exception.PaymentDeclinedException;
import hotelhub.model.Booking;
import hotelhub.model.Guest;
import hotelhub.model.HousekeepingTask;
import hotelhub.model.MembershipLevel;
import hotelhub.model.Money;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * The scenarios of Appendix A. Each one runs on a brand-new hotel created by Main
 * (fresh repositories, its own clock), starting on 1 February 2026.
 */
public final class AcceptanceScenarios {

    private static final int YEAR = 2026;
    private static final LocalDate START = LocalDate.of(YEAR, 2, 1);

    private final Supplier<HotelSystem> factory;

    private AcceptanceScenarios(Supplier<HotelSystem> factory) {
        this.factory = factory;
    }

    public static List<Scenario> all(Supplier<HotelSystem> factory) {
        AcceptanceScenarios s = new AcceptanceScenarios(factory);
        return List.of(
                scenario("P1 | REGULAR, Single, 3 nights, check-in 10 March, no extras", "174.00", s::p1),
                scenario("P2 | SILVER, Double, 2 nights, check-in 5 November, extra bed", "231.42", s::p2),
                scenario("P3 | GOLD, Suite, 8 nights, check-in 1 July, airport pickup + late checkout", "1702.56", s::p3),
                scenario("P4 | Ramadan Offer; REGULAR, Double, 3 nights, check-in 15 February", "266.22", s::p4),
                scenario("P5 | P2 created under Standard, then manager switches to Ramadan Offer", "231.42", s::p5),
                scenario("Y1 | Pay booking P1 with PayFast", "CONFIRMED via PayFast", s::y1),
                scenario("Y2 | REGULAR, Suite, 20 nights, check-in 1 November; pay with GlobalPay",
                        "total 3784.50; declined: Payment of 3784.50 declined by GlobalPay: amount is over the "
                                + "GlobalPay limit of 3000.00; booking PENDING", s::y2),
                scenario("Y3 | Manager switches to PayFast; pay the Y2 booking again", "CONFIRMED via PayFast", s::y3),
                scenario("R1 | P1 paid, cancelled 1 March (9 days before)", "refund 174.00", () -> s.refundOn(1)),
                scenario("R2 | P1 paid, cancelled 6 March (4 days before)", "refund 87.00", () -> s.refundOn(6)),
                scenario("R3 | P1 paid, cancelled 9 March (1 day before)", "refund 0.00", () -> s.refundOn(9)),
                scenario("R4 | P3 (GOLD) paid, cancelled 1 day before check-in", "refund 1702.56", s::r4),
                scenario("R5 | Cancel a PENDING (unpaid) booking", "CANCELLED; refund 0.00", s::r5),
                scenario("L1 | Room 201 booked 10-13 March; new booking 12-14 March",
                        "Rejected: Room 201 is not available from 2026-03-12 to 2026-03-14 "
                                + "(already booked 2026-03-10 to 2026-03-13)", s::l1),
                scenario("L2 | Room 201 booked 10-13 March; new booking 13-15 March", "Accepted", s::l2),
                scenario("L3 | Book room 302 (MAINTENANCE in rooms.txt)",
                        "Rejected: Room 302 is under MAINTENANCE and cannot be booked", s::l3),
                scenario("L4 | Check in a PENDING booking",
                        "Rejected: Cannot check in a booking that is PENDING", s::l4),
                scenario("L5 | Full flow: book -> pay -> check in -> check out",
                        "CHECKED_OUT; room DIRTY; open tasks 1; emails 4; sms 4; "
                                + "audit events CREATED,CONFIRMED,CHECKED_IN,CHECKED_OUT", s::l5),
                scenario("L6 | Housekeeping marks the L5 room as cleaned", "room AVAILABLE; task completed", s::l6),
                scenario("L7 | Guest without a phone number confirms a booking",
                        "confirmation email sent: true; sms sent: 0", s::l7),
                scenario("L8 | Create a guest with email \"ahmad.mail.com\"",
                        "Rejected: Invalid email address: ahmad.mail.com", s::l8),
                scenario("U1 | After L5 (before cleaning): undo the check-out",
                        "CHECKED_IN; room OCCUPIED; open tasks 0", s::u1),
                scenario("U2 | Redo after U1", "CHECKED_OUT; room DIRTY; open tasks 1", s::u2),
                scenario("U3 | Cancel P1 on 1 March (refund 174.00 paid), then undo",
                        "refund 174.00; undo refused: Cannot undo this cancellation: a refund of 174.00 has already "
                                + "been paid back to the guest, and refunded money cannot be taken back; "
                                + "booking still CANCELLED", s::u3));
    }

    // ------------------------------------------------------------------ pricing

    private String p1() {
        HotelSystem sys = fresh();
        return bookP1(sys).getTotalPrice().toString();
    }

    private String p2() {
        HotelSystem sys = fresh();
        return bookP2(sys).getTotalPrice().toString();
    }

    private String p3() {
        HotelSystem sys = fresh();
        return bookP3(sys).getTotalPrice().toString();
    }

    private String p4() {
        HotelSystem sys = fresh();
        sys.pricingPolicies().switchTo(sys.ramadanPolicy());
        Guest guest = guest(sys, MembershipLevel.REGULAR, null);
        return sys.bookings().createBooking(builder(sys, guest, "201", day(2, 15), day(2, 18)))
                .getTotalPrice().toString();
    }

    private String p5() {
        HotelSystem sys = fresh();
        Booking p2 = bookP2(sys);
        sys.pricingPolicies().switchTo(sys.ramadanPolicy());
        return sys.bookings().find(p2.getId()).getTotalPrice().toString();
    }

    // ------------------------------------------------------------------ payments

    private String y1() {
        HotelSystem sys = fresh();
        Booking p1 = bookP1(sys);
        sys.gateways().switchTo("PayFast");
        sys.bookings().pay(p1.getId());
        return paidStatus(sys, p1);
    }

    private String y2() {
        return payY2WithGlobalPay(fresh());
    }

    private String y3() {
        HotelSystem sys = fresh();
        payY2WithGlobalPay(sys);
        Booking y2 = sys.bookings().findAll().get(0);
        sys.gateways().switchTo("PayFast");
        sys.bookings().pay(y2.getId());
        return paidStatus(sys, y2);
    }

    private String payY2WithGlobalPay(HotelSystem sys) {
        Guest guest = guest(sys, MembershipLevel.REGULAR, null);
        Booking y2 = sys.bookings().createBooking(builder(sys, guest, "301", day(11, 1), day(11, 21)));
        sys.gateways().switchTo("GlobalPay");
        try {
            sys.bookings().pay(y2.getId());
            return "total " + y2.getTotalPrice() + "; payment unexpectedly accepted";
        } catch (PaymentDeclinedException e) {
            return "total " + y2.getTotalPrice() + "; declined: " + e.getMessage()
                    + "; booking " + sys.bookings().find(y2.getId()).getStatus();
        }
    }

    // ------------------------------------------------------------------ refunds

    private String refundOn(int marchDay) {
        HotelSystem sys = fresh();
        Booking p1 = bookP1(sys);
        sys.bookings().pay(p1.getId());
        sys.clock().setDate(day(3, marchDay));
        return "refund " + sys.bookings().cancel(p1.getId());
    }

    private String r4() {
        HotelSystem sys = fresh();
        Booking p3 = bookP3(sys);
        sys.bookings().pay(p3.getId());
        sys.clock().setDate(day(6, 30));
        return "refund " + sys.bookings().cancel(p3.getId());
    }

    private String r5() {
        HotelSystem sys = fresh();
        Booking pending = bookP1(sys);
        Money refund = sys.bookings().cancel(pending.getId());
        return sys.bookings().find(pending.getId()).getStatus() + "; refund " + refund;
    }

    // ------------------------------------------------------------------ rooms and lifecycle

    private String l1() {
        HotelSystem sys = fresh();
        Guest guest = guest(sys, MembershipLevel.REGULAR, null);
        sys.bookings().createBooking(builder(sys, guest, "201", day(3, 10), day(3, 13)));
        return attempt(() -> sys.bookings().createBooking(builder(sys, guest, "201", day(3, 12), day(3, 14))));
    }

    private String l2() {
        HotelSystem sys = fresh();
        Guest guest = guest(sys, MembershipLevel.REGULAR, null);
        sys.bookings().createBooking(builder(sys, guest, "201", day(3, 10), day(3, 13)));
        return attempt(() -> sys.bookings().createBooking(builder(sys, guest, "201", day(3, 13), day(3, 15))));
    }

    private String l3() {
        HotelSystem sys = fresh();
        Guest guest = guest(sys, MembershipLevel.REGULAR, null);
        return attempt(() -> sys.bookings().createBooking(builder(sys, guest, "302", day(3, 10), day(3, 13))));
    }

    private String l4() {
        HotelSystem sys = fresh();
        Booking pending = bookP1(sys);
        sys.clock().setDate(day(3, 10));
        return attempt(() -> sys.bookings().checkIn(pending.getId()));
    }

    private String l5() {
        HotelSystem sys = fresh();
        Booking booking = fullFlow(sys);
        String events = sys.audit().entries().stream()
                .map(e -> e.message())
                .filter(m -> m.startsWith("EVENT "))
                .map(m -> m.split(" ")[1])
                .collect(Collectors.joining(","));
        return lifecycle(sys, booking) + "; emails " + sys.emails().sent().size()
                + "; sms " + sys.sms().sent().size() + "; audit events " + events;
    }

    private String l6() {
        HotelSystem sys = fresh();
        Booking booking = fullFlow(sys);
        HousekeepingTask task = openTasks(sys).get(0);
        sys.housekeeping().markCleaned(task.getId());
        return "room " + booking.getRoom().getStatus() + "; task " + (task.isCompleted() ? "completed" : "open");
    }

    private String l7() {
        HotelSystem sys = fresh();
        Guest noPhone = guest(sys, MembershipLevel.REGULAR, null);
        Booking booking = sys.bookings().createBooking(builder(sys, noPhone, "102", day(3, 10), day(3, 13)));
        sys.bookings().pay(booking.getId());
        boolean confirmationEmail = sys.emails().sent().stream().anyMatch(m -> m.endsWith(": CONFIRMED"));
        return "confirmation email sent: " + confirmationEmail + "; sms sent: " + sys.sms().sent().size();
    }

    private String l8() {
        HotelSystem sys = fresh();
        return attempt(() -> sys.guests().register("Ahmad", "ahmad.mail.com", null, MembershipLevel.REGULAR));
    }

    // ------------------------------------------------------------------ undo / redo

    private String u1() {
        HotelSystem sys = fresh();
        Booking booking = fullFlow(sys);
        sys.history().undo();
        return lifecycle(sys, booking);
    }

    private String u2() {
        HotelSystem sys = fresh();
        Booking booking = fullFlow(sys);
        sys.history().undo();
        sys.history().redo();
        return lifecycle(sys, booking);
    }

    private String u3() {
        HotelSystem sys = fresh();
        Booking p1 = bookP1(sys);
        sys.bookings().pay(p1.getId());
        sys.clock().setDate(day(3, 1));
        sys.history().run(new CancelBookingCommand(sys.bookings(), sys.audit(), p1.getId()));
        String refund = sys.bookings().find(p1.getId()).getRefundedAmount().toString();
        try {
            sys.history().undo();
            return "refund " + refund + "; undo was allowed";
        } catch (HotelException e) {
            return "refund " + refund + "; undo refused: " + e.getMessage()
                    + "; booking still " + sys.bookings().find(p1.getId()).getStatus();
        }
    }

    // ------------------------------------------------------------------ helpers

    private HotelSystem fresh() {
        HotelSystem sys = factory.get();
        sys.clock().setDate(START);
        return sys;
    }

    private static Scenario scenario(String id, String expected, Supplier<String> body) {
        return new Scenario() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public String expected() {
                return expected;
            }

            @Override
            public String run() {
                return body.get();
            }
        };
    }

    private static LocalDate day(int month, int dayOfMonth) {
        return LocalDate.of(YEAR, month, dayOfMonth);
    }

    private static Guest guest(HotelSystem sys, MembershipLevel level, String phone) {
        return sys.guests().register("Guest " + level, level.name().toLowerCase() + "@mail.com", phone, level);
    }

    private static BookingBuilder builder(HotelSystem sys, Guest guest, String room, LocalDate in, LocalDate out) {
        return new BookingBuilder().forGuest(guest).inRoom(sys.bookings().findRoom(room)).from(in).to(out);
    }

    private static Booking bookP1(HotelSystem sys) {
        Guest guest = guest(sys, MembershipLevel.REGULAR, null);
        return sys.bookings().createBooking(builder(sys, guest, "101", day(3, 10), day(3, 13)));
    }

    private static Booking bookP2(HotelSystem sys) {
        Guest guest = guest(sys, MembershipLevel.SILVER, null);
        return sys.bookings().createBooking(builder(sys, guest, "201", day(11, 5), day(11, 7)).withExtraBed());
    }

    private static Booking bookP3(HotelSystem sys) {
        Guest guest = guest(sys, MembershipLevel.GOLD, null);
        return sys.bookings().createBooking(builder(sys, guest, "301", day(7, 1), day(7, 9))
                .withAirportPickup().withLateCheckout());
    }

    /** book → pay → check in → check out, using commands for the receptionist actions. */
    private static Booking fullFlow(HotelSystem sys) {
        Guest guest = sys.guests().register("Lina", "lina@mail.com", "0599000000", MembershipLevel.REGULAR);
        sys.clock().setDate(day(3, 1));
        CreateBookingCommand create = new CreateBookingCommand(sys.bookings(), sys.audit(),
                builder(sys, guest, "201", day(3, 10), day(3, 13)));
        sys.history().run(create);
        Booking booking = create.getCreated();
        sys.bookings().pay(booking.getId());
        sys.clock().setDate(day(3, 10));
        sys.history().run(new CheckInCommand(sys.bookings(), sys.audit(), booking.getId()));
        sys.clock().setDate(day(3, 13));
        sys.history().run(new CheckOutCommand(sys.bookings(), sys.audit(), booking.getId()));
        return booking;
    }

    private static String lifecycle(HotelSystem sys, Booking booking) {
        Booking current = sys.bookings().find(booking.getId());
        return current.getStatus() + "; room " + current.getRoom().getStatus()
                + "; open tasks " + openTasks(sys).size();
    }

    private static List<HousekeepingTask> openTasks(HotelSystem sys) {
        return sys.housekeeping().listTasks().stream().filter(t -> !t.isCompleted()).toList();
    }

    private static String paidStatus(HotelSystem sys, Booking booking) {
        Booking current = sys.bookings().find(booking.getId());
        return current.getStatus() + " via " + current.getPayment().map(p -> p.getProviderName()).orElse("-");
    }

    /** Runs an action and reports "Accepted" or "Rejected: <reason>". */
    private static String attempt(Runnable action) {
        try {
            action.run();
            return "Accepted";
        } catch (HotelException e) {
            return "Rejected: " + e.getMessage();
        }
    }
}
