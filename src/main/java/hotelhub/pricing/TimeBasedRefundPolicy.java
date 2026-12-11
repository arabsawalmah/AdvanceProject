package hotelhub.pricing;

import hotelhub.model.Money;

import java.math.BigDecimal;

/** 7+ days before check-in → 100%; 2–6 days → 50%; fewer than 2 days → 0%. */
public class TimeBasedRefundPolicy implements RefundPolicy {

    private static final int FULL_REFUND_MIN_DAYS = 7;
    private static final int HALF_REFUND_MIN_DAYS = 2;
    private static final BigDecimal HALF = new BigDecimal("0.50");

    @Override
    public Money refund(Money paid, RefundContext ctx) {
        long days = ctx.daysBeforeCheckIn();
        if (days >= FULL_REFUND_MIN_DAYS) {
            return paid.rounded();
        }
        if (days >= HALF_REFUND_MIN_DAYS) {
            return paid.times(HALF).rounded();
        }
        return Money.zero();
    }
}
