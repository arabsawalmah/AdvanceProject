package hotelhub.payment;

import hotelhub.exception.PaymentDeclinedException;
import hotelhub.model.Money;
import hotelhub.model.PaymentRecord;

/** «Target» of the Adapter pattern: the only payment API the rest of HotelHub knows. */
public interface PaymentGateway {

    String providerName();

    /** @throws PaymentDeclinedException if the provider declines the payment */
    PaymentRecord charge(String bookingId, Money amount);

    /** @throws PaymentDeclinedException if the provider rejects the refund */
    void refund(PaymentRecord record, Money amount);
}
