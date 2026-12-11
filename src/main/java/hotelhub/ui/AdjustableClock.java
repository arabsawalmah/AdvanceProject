package hotelhub.ui;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * A Clock whose date can be changed, so date rules (summer season, check-in day,
 * refund days, no-show) can be demonstrated on any date. Injected wherever "today" is needed.
 */
public class AdjustableClock extends Clock {

    private static final LocalTime DEMO_TIME = LocalTime.of(10, 0);

    private final ZoneId zone;
    private Instant current;

    public AdjustableClock(LocalDate startDate) {
        this(startDate, ZoneId.systemDefault());
    }

    public AdjustableClock(LocalDate startDate, ZoneId zone) {
        this.zone = zone;
        setDate(startDate);
    }

    public void setDate(LocalDate date) {
        this.current = date.atTime(DEMO_TIME).atZone(zone).toInstant();
    }

    public LocalDate today() {
        return LocalDate.now(this);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new AdjustableClock(LocalDate.ofInstant(current, zone), zone);
    }

    @Override
    public Instant instant() {
        return current;
    }
}
