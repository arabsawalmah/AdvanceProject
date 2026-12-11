package hotelhub.event;

import java.util.ArrayList;
import java.util.List;

public class BookingEventPublisher {

    private final List<BookingEventListener> listeners = new ArrayList<>();

    public void subscribe(BookingEventListener l) {
        listeners.add(l);
    }

    public void unsubscribe(BookingEventListener l) {
        listeners.remove(l);
    }

    public void publish(BookingEvent e) {
        for (BookingEventListener l : List.copyOf(listeners)) {
            l.onEvent(e);
        }
    }
}
