package hotelhub.payment;

import com.thirdparty.PayFastClient;
import hotelhub.exception.PaymentDeclinedException;
import hotelhub.model.Money;
import hotelhub.model.PaymentRecord;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * «Adapter» for the PayFast SDK: converts Money to cents and turns PayFast's
 * integer error codes into PaymentDeclinedException.
 */
public class PayFastAdapter implements PaymentGateway {

    private static final String PROVIDER = "PayFast";
    private static final String MERCHANT_KEY = "NABLUS-GRAND-HOTEL";
    private static final String CURRENCY = "ILS";
    private static final int SUCCESS = 0;
    private static final Map<Integer, String> ERRORS = Map.of(
            402, "invalid amount",
            451, "amount is over the PayFast limit of 5000.00");

    private final PayFastClient client;
    private final AtomicInteger sequence = new AtomicInteger();

    public PayFastAdapter(PayFastClient client) {
        this.client = client;
    }

    @Override
    public String providerName() {
        return PROVIDER;
    }

    @Override
    public PaymentRecord charge(String bookingId, Money amount) {
        Money rounded = amount.rounded();
        int code = client.makeTxn(MERCHANT_KEY, toCents(rounded), CURRENCY);
        if (code != SUCCESS) {
            throw new PaymentDeclinedException("Payment of " + rounded + " declined by " + PROVIDER
                    + ": " + describe(code));
        }
        // PayFast returns no transaction id, so the adapter creates one.
        String transactionId = "PF-" + bookingId + "-" + sequence.incrementAndGet();
        return new PaymentRecord(transactionId, PROVIDER, rounded);
    }

    @Override
    public void refund(PaymentRecord record, Money amount) {
        Money rounded = amount.rounded();
        int code = client.reverseTxn(MERCHANT_KEY, toCents(rounded));
        if (code != SUCCESS) {
            throw new PaymentDeclinedException("Refund of " + rounded + " for " + record.getTransactionId()
                    + " rejected by " + PROVIDER + ": " + describe(code));
        }
    }

    private static long toCents(Money amount) {
        return amount.getAmount().movePointRight(2).longValueExact();
    }

    private static String describe(int code) {
        return ERRORS.getOrDefault(code, "error code " + code);
    }
}
