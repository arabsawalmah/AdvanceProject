package hotelhub.pricing;

import hotelhub.model.Money;

/** «Strategy»: turns the subtotal into the pre-VAT amount. */
public interface PricingPolicy {

    String name();

    Money adjust(Money subtotal, PricingContext ctx);
}
