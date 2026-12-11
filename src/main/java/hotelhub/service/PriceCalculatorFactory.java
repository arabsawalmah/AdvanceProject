package hotelhub.service;

import hotelhub.model.BookingExtras;
import hotelhub.pricing.AirportPickupDecorator;
import hotelhub.pricing.BasePriceCalculator;
import hotelhub.pricing.ExtraBedDecorator;
import hotelhub.pricing.LateCheckoutDecorator;
import hotelhub.pricing.PriceCalculator;

/** Builds the Decorator chain for the extras chosen in a booking. */
public class PriceCalculatorFactory {

    public PriceCalculator forExtras(BookingExtras extras) {
        PriceCalculator calc = new BasePriceCalculator();
        if (extras.hasExtraBed()) {
            calc = new ExtraBedDecorator(calc);
        }
        if (extras.hasAirportPickup()) {
            calc = new AirportPickupDecorator(calc);
        }
        if (extras.hasLateCheckout()) {
            calc = new LateCheckoutDecorator(calc);
        }
        return calc;
    }
}
