package hotelhub.exception;

/** A booking, room, guest or task with the given id does not exist. */
public class NotFoundException extends HotelException {

    public NotFoundException(String message) {
        super(message);
    }
}
