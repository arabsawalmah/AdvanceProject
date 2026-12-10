package hotelhub.exception;

/** Base class of every business error in HotelHub. Unchecked, so services stay clean. */
public abstract class HotelException extends RuntimeException {

    protected HotelException(String message) {
        super(message);
    }
}
