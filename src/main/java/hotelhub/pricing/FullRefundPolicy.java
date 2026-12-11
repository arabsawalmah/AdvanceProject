package hotelhub.pricing;

import hotelhub.model.Money;

/** GOLD members always get 100% back. */
public class FullRefundPolicy implements RefundPolicy {

    @Override
    public Money refund(Money paid, RefundContext ctx) {
        return paid.rounded();
    }
}
