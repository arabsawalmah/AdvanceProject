package hotelhub.exception;

/** Thrown when an e-mail address does not have a valid format. */
public class InvalidEmailException extends HotelException {

    public InvalidEmailException(String value) {
        super("Invalid email address: " + value);
    }
}
