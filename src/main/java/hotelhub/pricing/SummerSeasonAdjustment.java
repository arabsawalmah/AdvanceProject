package hotelhub.pricing;

import hotelhub.model.Money;

import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumSet;
import java.util.Set;

/** Check-in in July or August: ×1.20 (based on the check-in date, not on today). */
public class SummerSeasonAdjustment implements PriceAdjustment {

    private static final Set<Month> SUMMER_MONTHS = EnumSet.of(Month.JULY, Month.AUGUST);
    private static final BigDecimal SUMMER_FACTOR = new BigDecimal("1.20");

    @Override
    public Money apply(Money amount, PricingContext ctx) {
        return SUMMER_MONTHS.contains(ctx.checkIn().getMonth()) ? amount.times(SUMMER_FACTOR) : amount;
    }
}
