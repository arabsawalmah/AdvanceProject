package hotelhub.service;

import hotelhub.model.Money;
import hotelhub.pricing.PriceCalculator;
import hotelhub.pricing.PricingContext;
import hotelhub.pricing.PricingPolicyHolder;

import java.math.BigDecimal;

/**
 * total = round( activePolicy.adjust(subtotal) × 1.16 , 2, HALF_UP ).
 * No intermediate rounding.
 */
public class PricingService {

    private final PricingPolicyHolder policyHolder;
    private final BigDecimal vatRate = new BigDecimal("1.16");

    public PricingService(PricingPolicyHolder holder) {
        this.policyHolder = holder;
    }

    public Money calculateTotal(PricingContext ctx, PriceCalculator calc) {
        Money subtotal = calc.subtotal(ctx);
        Money adjusted = policyHolder.get().adjust(subtotal, ctx);
        return adjusted.times(vatRate).rounded();
    }
}
