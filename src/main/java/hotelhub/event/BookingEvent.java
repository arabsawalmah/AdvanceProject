package hotelhub.event;

import hotelhub.model.Booking;

import java.time.LocalDateTime;


public final class BookingEvent {

    private final Booking booking;
    private final BookingEventType type;
    private final LocalDateTime timestamp;
    private final String note;

    public BookingEvent(Booking booking, BookingEventType type, LocalDateTime timestamp, String note) {
        this.booking = booking;
        this.type = type;
        this.timestamp = timestamp;
        this.note = note == null ? "" : note;
    }

    public Booking getBooking() {
        return booking;
    }

    public BookingEventType getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }
}
