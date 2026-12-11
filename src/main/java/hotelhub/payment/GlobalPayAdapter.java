package hotelhub.payment;

import com.thirdparty.GlobalPayGateway;
import hotelhub.exception.PaymentDeclinedException;
import hotelhub.model.Money;
import hotelhub.model.PaymentRecord;

/**
 * «Adapter» for the GlobalPay SDK: catches GlobalPayException and rethrows our
 * own PaymentDeclinedException, so the SDK exception type never leaves this class.
 */
public class GlobalPayAdapter implements PaymentGateway {

    private static final String PROVIDER = "GlobalPay";
    private static final String API_TOKEN = "nablus-grand-hotel-token";
    private static final String CURRENCY = "ILS";
    private static final String OVER_LIMIT_MARKER = "over limit";

    private final GlobalPayGateway gateway;

    public GlobalPayAdapter(GlobalPayGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public String providerName() {
        return PROVIDER;
    }

    @Override
    public PaymentRecord charge(String bookingId, Money amount) {
        Money rounded = amount.rounded();
        try {
            String transactionId = gateway.charge(API_TOKEN, rounded.getAmount(), CURRENCY, bookingId);
            return new PaymentRecord(transactionId, PROVIDER, rounded);
        } catch (GlobalPayGateway.GlobalPayException e) {
            throw new PaymentDeclinedException("Payment of " + rounded + " declined by " + PROVIDER
                    + ": " + describe(e.getMessage()));
        }
    }

    @Override
    public void refund(PaymentRecord record, Money amount) {
        Money rounded = amount.rounded();
        try {
            gateway.refund(API_TOKEN, record.getTransactionId(), rounded.getAmount());
        } catch (GlobalPayGateway.GlobalPayException e) {
            throw new PaymentDeclinedException("Refund of " + rounded + " for " + record.getTransactionId()
                    + " rejected by " + PROVIDER + ": " + describe(e.getMessage()));
        }
    }

    private static String describe(String sdkMessage) {
        return sdkMessage != null && sdkMessage.contains(OVER_LIMIT_MARKER)
                ? "amount is over the GlobalPay limit of 3000.00"
                : "invalid amount";
    }
}
