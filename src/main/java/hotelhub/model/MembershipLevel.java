package hotelhub.model;

import java.math.BigDecimal;

/** Each level carries its own discount factor, so pricing never needs an if-chain on it. */
public enum MembershipLevel {
    REGULAR(new BigDecimal("1.00")),
    SILVER(new BigDecimal("0.95")),
    GOLD(new BigDecimal("0.90"));

    private final BigDecimal discountFactor;

    MembershipLevel(BigDecimal discountFactor) {
        this.discountFactor = discountFactor;
    }

    public BigDecimal discountFactor() {
        return discountFactor;
    }
}
