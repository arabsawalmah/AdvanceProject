package hotelhub.command;

import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Money;
import hotelhub.notification.AuditLog;
import hotelhub.service.BookingService;

public class CancelBookingCommand extends AbstractCommand {

    private final String bookingId;
    private Money refundPaid = Money.zero();

    public CancelBookingCommand(BookingService bookingService, AuditLog audit, String bookingId) {
        super(bookingService, audit);
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        refundPaid = bookingService.cancel(bookingId);
        audit.record("  booking " + bookingId + " cancelled, refund paid " + refundPaid);
    }

    /** Money that was already paid back to the guest cannot be taken back. */
    @Override
    public void undo() {
        if (refundPaid.isPositive()) {
            throw new UndoNotAllowedException("Cannot undo this cancellation: a refund of " + refundPaid
                    + " has already been paid back to the guest, and refunded money cannot be taken back");
        }
        bookingService.revertCancel(bookingId);
    }

    @Override
    public String description() {
        return "Cancel booking " + bookingId;
    }
}
