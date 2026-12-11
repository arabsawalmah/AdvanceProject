package hotelhub.command;

import hotelhub.model.Booking.BookingBuilder;
import hotelhub.model.Booking;
import hotelhub.notification.AuditLog;
import hotelhub.service.BookingService;

public class CreateBookingCommand extends AbstractCommand {

    private final BookingBuilder builder;
    private Booking created;

    public CreateBookingCommand(BookingService bookingService, AuditLog audit, BookingBuilder builder) {
        super(bookingService, audit);
        this.builder = builder;
    }

    /** On redo the booking is created again from the same builder (it gets a new id). */
    @Override
    public void execute() {
        created = bookingService.createBooking(builder);
        audit.record("  booking " + created.getId() + " created, total " + created.getTotalPrice());
    }

    /** Removes the booking; refused if it has already been paid. */
    @Override
    public void undo() {
        bookingService.removeBooking(created.getId());
    }

    @Override
    public String description() {
        return created == null
                ? "Create booking"
                : "Create booking " + created.getId() + " (" + created.getGuest().getName() + ", room "
                  + created.getRoom().getNumber() + ", " + created.getPeriod() + ")";
    }

    public Booking getCreated() {
        return created;
    }
}
