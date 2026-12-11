package hotelhub.pricing;

import hotelhub.model.Money;

import java.math.BigDecimal;

/** «ConcreteStrategy»: all Standard adjustments are replaced by a single ×0.85. */
public class RamadanOfferPolicy implements PricingPolicy {

    private static final BigDecimal RAMADAN_FACTOR = new BigDecimal("0.85");

    @Override
    public String name() {
        return "Ramadan Offer";
    }

    @Override
    public Money adjust(Money subtotal, PricingContext ctx) {
        return subtotal.times(RAMADAN_FACTOR);
    }
}
