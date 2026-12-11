package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventListener;
import hotelhub.model.Booking;

/** «ConcreteObserver»: writes every booking event to the audit log. */
public class AuditLogListener implements BookingEventListener {

    private final AuditLog log;

    public AuditLogListener(AuditLog log) {
        this.log = log;
    }

    @Override
    public void onEvent(BookingEvent e) {
        Booking b = e.getBooking();
        log.record("EVENT " + e.getType() + " booking " + b.getId() + " (guest " + b.getGuest().getName()
                + ", room " + b.getRoom().getNumber() + ", now " + b.getStatus() + ")"
                + (e.getNote().isEmpty() ? "" : " - " + e.getNote()) + " @ " + e.getTimestamp());
    }
}
