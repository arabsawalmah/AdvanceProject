package hotelhub.pricing;

import hotelhub.model.Money;

import java.math.BigDecimal;

/** 7 or more nights: ×0.90. */
public class LongStayAdjustment implements PriceAdjustment {

    private static final int MIN_NIGHTS = 7;
    private static final BigDecimal LONG_STAY_FACTOR = new BigDecimal("0.90");

    @Override
    public Money apply(Money amount, PricingContext ctx) {
        return ctx.nights() >= MIN_NIGHTS ? amount.times(LONG_STAY_FACTOR) : amount;
    }
}
