package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventListener;
import hotelhub.model.Guest;

/** «ConcreteObserver»: texts the guest, but only if they gave a phone number. */
public class SmsNotifier implements BookingEventListener {

    private final SmsSender sender;

    public SmsNotifier(SmsSender sender) {
        this.sender = sender;
    }

    @Override
    public void onEvent(BookingEvent e) {
        Guest guest = e.getBooking().getGuest();
        guest.getPhone().ifPresent(phone ->
                sender.send(phone, "HotelHub: booking " + e.getBooking().getId() + " " + e.getType()));
    }
}
