package hotelhub.state;

import hotelhub.model.BookingStatus;

/** Final state: no further actions are allowed. */
public class CheckedOutState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_OUT;
    }
}
