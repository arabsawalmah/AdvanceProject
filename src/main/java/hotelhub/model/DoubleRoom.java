package hotelhub.model;

import java.math.BigDecimal;

public class DoubleRoom extends Room {

    private static final Money BASE_RATE = Money.of(new BigDecimal("80.00"));
    private static final Money BREAKFAST_FOR_TWO = Money.of(new BigDecimal("10.00")); // per night

    public DoubleRoom(String number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public Money nightlyCharge() {
        return BASE_RATE.plus(BREAKFAST_FOR_TWO);
    }

    @Override
    public Money oneTimeCharge() {
        return Money.zero();
    }

    @Override
    public String typeName() {
        return "DOUBLE";
    }
}
