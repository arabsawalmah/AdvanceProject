package hotelhub.command;

import hotelhub.notification.AuditLog;
import hotelhub.service.BookingService;

public class CheckOutCommand extends AbstractCommand {

    private final String bookingId;

    public CheckOutCommand(BookingService bookingService, AuditLog audit, String bookingId) {
        super(bookingService, audit);
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkOut(bookingId);
    }

    /** Booking → CHECKED_IN, room → OCCUPIED, housekeeping task removed. */
    @Override
    public void undo() {
        bookingService.revertCheckOut(bookingId);
    }

    @Override
    public String description() {
        return "Check out booking " + bookingId;
    }
}
