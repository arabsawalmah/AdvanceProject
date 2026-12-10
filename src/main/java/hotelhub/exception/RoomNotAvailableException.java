package hotelhub.exception;

/** The room cannot be booked or checked into (overlap, maintenance, not cleaned yet). */
public class RoomNotAvailableException extends HotelException {

    public RoomNotAvailableException(String message) {
        super(message);
    }
}
