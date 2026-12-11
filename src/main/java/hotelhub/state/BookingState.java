package hotelhub.state;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.service.PaymentService;

import java.time.LocalDate;

/** «State»: each implementation decides which actions are allowed and the next state. */
public interface BookingState {

    BookingStatus status();

    void pay(Booking ctx, PaymentService payments);

    void checkIn(Booking ctx, LocalDate today);

    void checkOut(Booking ctx);

    void cancel(Booking ctx, LocalDate today);

    void markNoShow(Booking ctx, LocalDate today);
}
