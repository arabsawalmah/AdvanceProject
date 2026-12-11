package hotelhub.pricing;

import hotelhub.model.Money;

/** «Strategy» for refunds. */
public interface RefundPolicy {

    Money refund(Money paid, RefundContext ctx);
}
