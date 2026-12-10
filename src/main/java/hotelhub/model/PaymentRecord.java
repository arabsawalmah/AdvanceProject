package hotelhub.model;

/**
 * Immutable record of a successful payment. Keeps the provider name so the
 * refund goes back through the same provider, even if the manager switched since.
 */
public final class PaymentRecord {

    private final String transactionId;
    private final String providerName;
    private final Money amount;

    public PaymentRecord(String transactionId, String providerName, Money amount) {
        this.transactionId = transactionId;
        this.providerName = providerName;
        this.amount = amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getProviderName() {
        return providerName;
    }

    public Money getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return amount + " via " + providerName + " (" + transactionId + ")";
    }
}
