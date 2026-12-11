package hotelhub.state;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.Room;

import java.time.LocalDate;

public class ConfirmedState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CONFIRMED;
    }

    /** Only on the check-in date, and only into a clean (AVAILABLE) room. */
    @Override
    public void checkIn(Booking ctx, LocalDate today) {
        LocalDate checkInDate = ctx.getPeriod().getCheckIn();
        if (!today.equals(checkInDate)) {
            throw new InvalidStateTransitionException("Booking " + ctx.getId()
                    + " can only be checked in on its check-in date (" + checkInDate + "), today is " + today);
        }
        Room room = ctx.getRoom();
        room.assertCheckInAllowed();
        room.markOccupied();
        ctx.setState(new CheckedInState());
    }

    /** The refund amount is decided by the RefundService (refund-policy Strategy). */
    @Override
    public void cancel(Booking ctx, LocalDate today) {
        ctx.setState(new CancelledState());
    }

    /** Allowed on or after the check-in date; no refund is given. */
    @Override
    public void markNoShow(Booking ctx, LocalDate today) {
        LocalDate checkInDate = ctx.getPeriod().getCheckIn();
        if (today.isBefore(checkInDate)) {
            throw new InvalidStateTransitionException("Booking " + ctx.getId()
                    + " can only be marked as no-show on or after its check-in date (" + checkInDate + ")");
        }
        ctx.setState(new NoShowState());
    }
}
