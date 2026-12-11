package hotelhub.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;

public class CheckedInState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_IN;
    }

    /** The room becomes DIRTY; the housekeeping task is created by the HousekeepingListener. */
    @Override
    public void checkOut(Booking ctx) {
        ctx.getRoom().markDirty();
        ctx.setState(new CheckedOutState());
    }
}
