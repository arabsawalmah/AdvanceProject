package hotelhub.pricing;

import hotelhub.model.Money;

import java.math.BigDecimal;

public class ExtraBedDecorator extends PriceDecorator {

    private static final Money PER_NIGHT = Money.of(new BigDecimal("15.00"));

    public ExtraBedDecorator(PriceCalculator inner) {
        super(inner);
    }

    @Override
    protected Money extraCharge(PricingContext ctx) {
        return PER_NIGHT.times(ctx.nights());
    }
}
