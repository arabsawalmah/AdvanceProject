package hotelhub.state;

import hotelhub.model.BookingStatus;

/** Final state: the guest did not arrive; no refund. */
public class NoShowState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.NO_SHOW;
    }
}
