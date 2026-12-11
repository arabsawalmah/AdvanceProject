package hotelhub.pricing;

import hotelhub.model.DateRange;
import hotelhub.model.Guest;
import hotelhub.model.Room;

import java.time.LocalDate;

/** Immutable input of a price calculation. */
public final class PricingContext {

    private final Guest guest;
    private final Room room;
    private final DateRange period;

    public PricingContext(Guest guest, Room room, DateRange period) {
        this.guest = guest;
        this.room = room;
        this.period = period;
    }

    public int nights() {
        return period.nights();
    }

    public LocalDate checkIn() {
        return period.getCheckIn();
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public DateRange getPeriod() {
        return period;
    }
}
