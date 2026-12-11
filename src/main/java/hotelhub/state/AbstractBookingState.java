package hotelhub.state;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.Booking;
import hotelhub.service.PaymentService;

import java.time.LocalDate;

/**
 * Default behaviour: every action is refused. Concrete states override only
 * the actions they allow, so no class implements a method it doesn't need.
 */
public abstract class AbstractBookingState implements BookingState {

    @Override
    public void pay(Booking ctx, PaymentService payments) {
        throw reject("pay");
    }

    @Override
    public void checkIn(Booking ctx, LocalDate today) {
        throw reject("check in");
    }

    @Override
    public void checkOut(Booking ctx) {
        throw reject("check out");
    }

    @Override
    public void cancel(Booking ctx, LocalDate today) {
        throw reject("cancel");
    }

    @Override
    public void markNoShow(Booking ctx, LocalDate today) {
        throw reject("mark as no-show");
    }

    protected InvalidStateTransitionException reject(String action) {
        return new InvalidStateTransitionException(
                "Cannot " + action + " a booking that is " + status());
    }
}
