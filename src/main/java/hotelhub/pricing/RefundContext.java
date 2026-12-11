package hotelhub.pricing;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Immutable input of a refund calculation. */
public final class RefundContext {

    private final LocalDate today;
    private final LocalDate checkIn;

    public RefundContext(LocalDate today, LocalDate checkIn) {
        this.today = today;
        this.checkIn = checkIn;
    }

    public long daysBeforeCheckIn() {
        return ChronoUnit.DAYS.between(today, checkIn);
    }
}
