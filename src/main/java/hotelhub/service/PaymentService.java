package hotelhub.service;

import hotelhub.model.Money;
import hotelhub.model.PaymentRecord;
import hotelhub.payment.PaymentGatewayRegistry;

/**
 * Takes money through the active provider and pays refunds back through the
 * provider that took the original payment. Knows nothing about bookings.
 */
public class PaymentService {

    private final PaymentGatewayRegistry registry;

    public PaymentService(PaymentGatewayRegistry registry) {
        this.registry = registry;
    }

    public PaymentRecord charge(String bookingId, Money amount) {
        return registry.active().charge(bookingId, amount);
    }

    public void refund(PaymentRecord record, Money amount) {
        registry.byName(record.getProviderName()).refund(record, amount);
    }
}
