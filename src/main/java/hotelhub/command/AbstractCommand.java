package hotelhub.command;

import hotelhub.notification.AuditLog;
import hotelhub.service.BookingService;

/** Shared receiver (BookingService) and audit log for every receptionist command. */
public abstract class AbstractCommand implements Command {

    protected final BookingService bookingService;
    protected final AuditLog audit;

    protected AbstractCommand(BookingService bookingService, AuditLog audit) {
        this.bookingService = bookingService;
        this.audit = audit;
    }
}
