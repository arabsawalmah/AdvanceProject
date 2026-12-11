package hotelhub.pricing;

import hotelhub.model.Money;

/** One multiplier of the Standard policy. Returns the amount unchanged when it doesn't apply. */
public interface PriceAdjustment {

    Money apply(Money amount, PricingContext ctx);
}
