package hotelhub.pricing;

import hotelhub.model.Money;

import java.util.List;

/** «ConcreteStrategy»: applies its adjustments in order (summer, long stay, membership). */
public class StandardPricingPolicy implements PricingPolicy {

    private final List<PriceAdjustment> adjustments;

    public StandardPricingPolicy(List<PriceAdjustment> adjustments) {
        this.adjustments = List.copyOf(adjustments);
    }

    @Override
    public String name() {
        return "Standard";
    }

    @Override
    public Money adjust(Money subtotal, PricingContext ctx) {
        Money amount = subtotal;
        for (PriceAdjustment adjustment : adjustments) {
            amount = adjustment.apply(amount, ctx);
        }
        return amount;
    }
}
