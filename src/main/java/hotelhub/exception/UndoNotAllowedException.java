package hotelhub.exception;

/** An undo (or redo) would break a business rule, e.g. undoing a refunded cancellation. */
public class UndoNotAllowedException extends HotelException {

    public UndoNotAllowedException(String message) {
        super(message);
    }
}
