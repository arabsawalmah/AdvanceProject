package hotelhub.exception;

/** Missing booking data or invalid dates (e.g. check-out not after check-in). */
public class InvalidBookingException extends HotelException {

    public InvalidBookingException(String message) {
        super(message);
    }
}
