package hotelhub.exception;

/**
 * A payment provider declined a payment or refund.
 * Adapters translate SDK error codes / SDK exceptions into this exception,
 * so nothing provider-specific leaks into the rest of the system.
 */
public class PaymentDeclinedException extends HotelException {

    public PaymentDeclinedException(String message) {
        super(message);
    }
}
