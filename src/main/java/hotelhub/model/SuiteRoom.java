package hotelhub.model;

import java.math.BigDecimal;

public class SuiteRoom extends Room {

    private static final Money BASE_RATE = Money.of(new BigDecimal("150.00"));
    private static final Money BUTLER_SERVICE = Money.of(new BigDecimal("30.00"));  // per night
    private static final Money WELCOME_BASKET = Money.of(new BigDecimal("25.00"));  // once per booking

    public SuiteRoom(String number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public Money nightlyCharge() {
        return BASE_RATE.plus(BUTLER_SERVICE);
    }

    @Override
    public Money oneTimeCharge() {
        return WELCOME_BASKET;
    }

    @Override
    public String typeName() {
        return "SUITE";
    }
}
