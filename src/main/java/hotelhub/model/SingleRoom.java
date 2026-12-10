package hotelhub.model;

import java.math.BigDecimal;

public class SingleRoom extends Room {

    private static final Money BASE_RATE = Money.of(new BigDecimal("50.00"));

    public SingleRoom(String number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public Money nightlyCharge() {
        return BASE_RATE;
    }

    @Override
    public Money oneTimeCharge() {
        return Money.zero();
    }

    @Override
    public String typeName() {
        return "SINGLE";
    }
}
