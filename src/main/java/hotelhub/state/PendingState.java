package hotelhub.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.PaymentRecord;
import hotelhub.service.PaymentService;

import java.time.LocalDate;

public class PendingState extends AbstractBookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.PENDING;
    }

    /** Charges first; if the provider declines, the exception leaves the booking PENDING. */
    @Override
    public void pay(Booking ctx, PaymentService payments) {
        PaymentRecord record = payments.charge(ctx.getId(), ctx.getTotalPrice());
        ctx.recordPayment(record);
        ctx.setState(new ConfirmedState());
    }

    /** Nothing was paid, so there is nothing to refund. */
    @Override
    public void cancel(Booking ctx, LocalDate today) {
        ctx.setState(new CancelledState());
    }
}
