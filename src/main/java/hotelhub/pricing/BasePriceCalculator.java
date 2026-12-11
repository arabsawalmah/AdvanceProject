package hotelhub.pricing;

import hotelhub.model.Money;

/** «ConcreteComponent»: room charges only. The room decides its own price (polymorphism). */
public class BasePriceCalculator implements PriceCalculator {

    @Override
    public Money subtotal(PricingContext ctx) {
        return ctx.getRoom().roomCharge(ctx.nights());
    }
}
