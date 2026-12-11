package hotelhub.pricing;

import hotelhub.model.Money;

/** «Decorator»: wraps another calculator and adds the charge of one extra. */
public abstract class PriceDecorator implements PriceCalculator {

    protected final PriceCalculator inner;

    protected PriceDecorator(PriceCalculator inner) {
        this.inner = inner;
    }

    @Override
    public Money subtotal(PricingContext ctx) {
        return inner.subtotal(ctx).plus(extraCharge(ctx));
    }

    protected abstract Money extraCharge(PricingContext ctx);
}
