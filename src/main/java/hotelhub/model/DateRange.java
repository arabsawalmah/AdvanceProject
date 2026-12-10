package hotelhub.model;

import hotelhub.exception.InvalidBookingException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Immutable stay period [checkIn, checkOut).
 * The check-out day is not an occupied night, so a new stay may start on it.
 */
public final class DateRange {

    private final LocalDate checkIn;
    private final LocalDate checkOut;

    private DateRange(LocalDate checkIn, LocalDate checkOut) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public static DateRange of(LocalDate in, LocalDate out) {
        if (in == null || out == null) {
            throw new InvalidBookingException("Check-in and check-out dates are required");
        }
        if (!out.isAfter(in)) {
            throw new InvalidBookingException(
                    "Check-out (" + out + ") must be after check-in (" + in + ")");
        }
        return new DateRange(in, out);
    }

    public int nights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /** Two half-open ranges overlap only if each starts before the other ends. */
    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }

    /** True if the night starting on {@code d} belongs to this stay. */
    public boolean contains(LocalDate d) {
        return !d.isBefore(checkIn) && d.isBefore(checkOut);
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || o.getClass() != DateRange.class) return false;
        DateRange other = (DateRange) o;
        return checkIn.equals(other.checkIn) && checkOut.equals(other.checkOut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkIn, checkOut);
    }

    @Override
    public String toString() {
        return checkIn + " to " + checkOut;
    }
}
