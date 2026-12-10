package hotelhub.exception;

/** The current booking state does not allow the requested action. */
public class InvalidStateTransitionException extends HotelException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
