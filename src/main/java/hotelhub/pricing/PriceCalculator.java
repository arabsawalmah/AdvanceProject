package hotelhub.pricing;

import hotelhub.model.Money;

/** «Component» of the Decorator: calculates the subtotal (room charges + extras). */
public interface PriceCalculator {

    Money subtotal(PricingContext ctx);
}
