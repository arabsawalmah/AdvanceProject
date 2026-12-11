package hotelhub.pricing;

import java.util.Objects;

/** «Context» of the pricing Strategy: holds the active policy, switchable at runtime by the manager. */
public class PricingPolicyHolder {

    private PricingPolicy active;

    public PricingPolicyHolder(PricingPolicy initial) {
        this.active = Objects.requireNonNull(initial);
    }

    public PricingPolicy get() {
        return active;
    }

    public void switchTo(PricingPolicy p) {
        this.active = Objects.requireNonNull(p);
    }
}
