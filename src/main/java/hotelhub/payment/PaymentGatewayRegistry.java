package hotelhub.payment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds every registered gateway by provider name and knows which one is active.
 * The active provider comes from configuration and the manager can switch it at runtime,
 * without any if/switch on the provider.
 */
public class PaymentGatewayRegistry {

    private final Map<String, PaymentGateway> gateways = new LinkedHashMap<>();
    private String activeName;

    public void register(PaymentGateway g) {
        gateways.put(g.providerName(), g);
        if (activeName == null) {
            activeName = g.providerName();
        }
    }

    public PaymentGateway active() {
        return byName(activeName);
    }

    public PaymentGateway byName(String name) {
        PaymentGateway g = gateways.get(name);
        if (g == null) {
            throw new IllegalArgumentException("Unknown payment provider '" + name
                    + "'. Available: " + gateways.keySet());
        }
        return g;
    }

    public void switchTo(String name) {
        byName(name);              // validates the name
        activeName = name;
    }

    public String activeName() {
        return activeName;
    }

    public List<String> names() {
        return List.copyOf(gateways.keySet());
    }
}
