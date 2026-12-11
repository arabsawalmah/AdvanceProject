package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventListener;
import hotelhub.model.Booking;

/** «ConcreteObserver»: e-mails the guest about every booking event. */
public class EmailNotifier implements BookingEventListener {

    private final EmailSender sender;

    public EmailNotifier(EmailSender sender) {
        this.sender = sender;
    }

    @Override
    public void onEvent(BookingEvent e) {
        Booking b = e.getBooking();
        String subject = "Booking " + b.getId() + ": " + e.getType();
        String body = "Dear " + b.getGuest().getName() + ", your booking " + b.getId()
                + " (room " + b.getRoom().getNumber() + ", " + b.getPeriod() + ") is now " + b.getStatus()
                + (e.getNote().isEmpty() ? "." : ". Note: " + e.getNote());
        sender.send(b.getGuest().getEmail(), subject, body);
    }
}
