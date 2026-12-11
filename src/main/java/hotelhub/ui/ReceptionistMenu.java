package hotelhub.ui;

import hotelhub.model.Booking.BookingBuilder;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CommandHistory;
import hotelhub.command.CreateBookingCommand;
import hotelhub.exception.HotelException;
import hotelhub.model.Booking;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.notification.AuditLog;
import hotelhub.service.BookingService;
import hotelhub.service.GuestService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ReceptionistMenu implements RoleMenu {

    private final BookingService bookings;
    private final GuestService guests;
    private final CommandHistory history;
    private final AuditLog audit;
    private final Clock clock;
    private final ConsoleInput in;

    public ReceptionistMenu(BookingService bookings, GuestService guests, CommandHistory history,
                            AuditLog audit, Clock clock, ConsoleInput in) {
        this.bookings = bookings;
        this.guests = guests;
        this.history = history;
        this.audit = audit;
        this.clock = clock;
        this.in = in;
    }

    @Override
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("=== Receptionist (today " + LocalDate.now(clock) + ") ===");
            System.out.println(" 1) Register guest          2) List guests");
            System.out.println(" 3) List rooms              4) List bookings");
            System.out.println(" 5) Create booking          6) Pay booking");
            System.out.println(" 7) Check in                8) Check out");
            System.out.println(" 9) Cancel booking         10) Mark no-show");
            System.out.println("11) Undo                   12) Redo");
            System.out.println(" 0) Back");
            int choice = in.choice("> ");
            if (choice == 0) {
                return;
            }
            try {
                handle(choice);
            } catch (HotelException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (DateTimeParseException e) {
                System.out.println("ERROR: please enter the date as yyyy-MM-dd");
            }
        }
    }

    private void handle(int choice) {
        switch (choice) {
            case 1 -> registerGuest();
            case 2 -> guests.findAll().forEach(g -> System.out.println("  " + g));
            case 3 -> bookings.listRooms().forEach(r -> System.out.println("  " + r));
            case 4 -> bookings.findAll().forEach(b -> System.out.println("  " + b));
            case 5 -> createBooking();
            case 6 -> pay();
            case 7 -> runAndShow(new CheckInCommand(bookings, audit, in.text("Booking id: ")));
            case 8 -> runAndShow(new CheckOutCommand(bookings, audit, in.text("Booking id: ")));
            case 9 -> cancel();
            case 10 -> markNoShow();
            case 11 -> System.out.println("Undone: " + history.undo());
            case 12 -> System.out.println("Redone: " + history.redo());
            default -> System.out.println("Unknown option");
        }
    }

    private void registerGuest() {
        String name = in.text("Name: ");
        String email = in.text("Email: ");
        String phone = in.text("Phone (empty = none): ");
        MembershipLevel level = MembershipLevel.valueOf(
                in.text("Membership (REGULAR/SILVER/GOLD): ").toUpperCase());
        Guest guest = guests.register(name, email, phone, level);
        System.out.println("Registered " + guest);
    }

    private void createBooking() {
        Guest guest = guests.find(in.text("Guest id: "));
        BookingBuilder builder = new BookingBuilder()
                .forGuest(guest)
                .inRoom(bookings.findRoom(in.text("Room number: ")))
                .from(in.date("Check-in"))
                .to(in.date("Check-out"));
        if (in.yes("Extra bed (15/night)?")) builder.withExtraBed();
        if (in.yes("Airport pickup (20)?")) builder.withAirportPickup();
        if (in.yes("Late checkout (25)?")) builder.withLateCheckout();
        builder.withSpecialRequests(in.text("Special requests (empty = none): "));
        CreateBookingCommand command = new CreateBookingCommand(bookings, audit, builder);
        history.run(command);
        System.out.println("Created: " + command.getCreated());
    }

    private void pay() {
        String id = in.text("Booking id: ");
        try {
            bookings.pay(id);
            System.out.println("Paid: " + bookings.find(id));
        } catch (hotelhub.exception.PaymentDeclinedException e) {
            System.out.println("DECLINED: " + e.getMessage());
            System.out.println("Booking " + id + " stays " + bookings.find(id).getStatus());
        }
    }

    private void cancel() {
        String id = in.text("Booking id: ");
        history.run(new CancelBookingCommand(bookings, audit, id));
        Booking booking = bookings.find(id);
        System.out.println("Cancelled: " + booking);
        System.out.println("Refund paid: " + booking.getRefundedAmount());
    }

    private void markNoShow() {
        String id = in.text("Booking id: ");
        bookings.markNoShow(id);
        System.out.println("Marked: " + bookings.find(id));
    }

    private void runAndShow(hotelhub.command.Command command) {
        history.run(command);
        System.out.println("Done: " + command.description());
    }
}
