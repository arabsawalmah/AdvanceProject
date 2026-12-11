package hotelhub.pricing;

import hotelhub.model.Money;

/** REGULAR ×1.00, SILVER ×0.95, GOLD ×0.90: the level carries its own factor. */
public class MembershipAdjustment implements PriceAdjustment {

    @Override
    public Money apply(Money amount, PricingContext ctx) {
        return amount.times(ctx.getGuest().getMembership().discountFactor());
    }
}
