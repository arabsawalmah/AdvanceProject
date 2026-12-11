package hotelhub.pricing;

import hotelhub.model.Money;

import java.math.BigDecimal;

public class LateCheckoutDecorator extends PriceDecorator {

    private static final Money ONCE = Money.of(new BigDecimal("25.00"));

    public LateCheckoutDecorator(PriceCalculator inner) {
        super(inner);
    }

    @Override
    protected Money extraCharge(PricingContext ctx) {
        return ONCE;
    }
}
