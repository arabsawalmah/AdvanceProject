package hotelhub.command;

import hotelhub.notification.AuditLog;
import hotelhub.service.BookingService;

public class CheckInCommand extends AbstractCommand {

    private final String bookingId;

    public CheckInCommand(BookingService bookingService, AuditLog audit, String bookingId) {
        super(bookingService, audit);
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkIn(bookingId);
    }

    /** Booking back to CONFIRMED, room back to AVAILABLE. */
    @Override
    public void undo() {
        bookingService.revertCheckIn(bookingId);
    }

    @Override
    public String description() {
        return "Check in booking " + bookingId;
    }
}
