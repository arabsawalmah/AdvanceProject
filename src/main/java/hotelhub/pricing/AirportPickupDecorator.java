package hotelhub.pricing;

import hotelhub.model.Money;

import java.math.BigDecimal;

public class AirportPickupDecorator extends PriceDecorator {

    private static final Money ONCE = Money.of(new BigDecimal("20.00"));

    public AirportPickupDecorator(PriceCalculator inner) {
        super(inner);
    }

    @Override
    protected Money extraCharge(PricingContext ctx) {
        return ONCE;
    }
}
