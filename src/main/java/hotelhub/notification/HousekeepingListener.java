package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventListener;
import hotelhub.event.BookingEventType;
import hotelhub.service.HousekeepingService;

/**
 * «ConcreteObserver»: informs housekeeping of check-outs.
 * A CHECKED_OUT event creates a cleaning task; undoing a check-out removes it again.
 */
public class HousekeepingListener implements BookingEventListener {

    private final HousekeepingService service;

    public HousekeepingListener(HousekeepingService service) {
        this.service = service;
    }

    @Override
    public void onEvent(BookingEvent e) {
        if (e.getType() == BookingEventType.CHECKED_OUT) {
            service.createTaskFor(e.getBooking().getRoom());
        }
        if (e.getType() == BookingEventType.UNDONE
                && BookingEventType.CHECKED_OUT.name().equals(e.getNote())) {
            service.removeTaskFor(e.getBooking().getRoom());
        }
    }
}
