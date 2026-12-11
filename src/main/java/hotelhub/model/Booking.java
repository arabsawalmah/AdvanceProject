package hotelhub.model;

import hotelhub.exception.InvalidBookingException;
import hotelhub.service.PaymentService;
import hotelhub.state.BookingState;
import hotelhub.state.PendingState;

import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Booking entity and the Context of the State pattern.
 * Every lifecycle action is delegated to the current {@link BookingState};
 * the state decides whether the action is allowed and what the next state is.
 */
public class Booking {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final String id;
    private final Guest guest;
    private final Room room;
    private final DateRange period;
    private final BookingExtras extras;
    private BookingState state;
    private Money totalPrice;
    private PaymentRecord payment;
    private Money refundedAmount = Money.zero();

    /** Private: only {@link BookingBuilder#build()} can create a Booking, after validation. */
    private Booking(BookingBuilder builder) {
        this.id = "B" + SEQUENCE.incrementAndGet();
        this.guest = builder.getGuest();
        this.room = builder.getRoom();
        this.period = DateRange.of(builder.getCheckIn(), builder.getCheckOut());
        this.extras = new BookingExtras(builder.hasExtraBed(), builder.hasAirportPickup(),
                builder.hasLateCheckout(), builder.getSpecialRequests());
        this.state = new PendingState();
    }

    // ------------------------------------------------------------------ state machine

    /** Used by the state classes (and by undo) to move to the next state. */
    public void setState(BookingState s) {
        this.state = s;
    }

    public BookingStatus getStatus() {
        return state.status();
    }

    public void pay(PaymentService payments) {
        state.pay(this, payments);
    }

    public void checkIn(LocalDate today) {
        state.checkIn(this, today);
    }

    public void checkOut() {
        state.checkOut(this);
    }

    public void cancel(LocalDate today) {
        state.cancel(this, today);
    }

    public void markNoShow(LocalDate today) {
        state.markNoShow(this, today);
    }

    // ------------------------------------------------------------------ price, payment, refund

    /** The price is fixed once, when the booking is created; later policy changes don't affect it. */
    public void assignPrice(Money total) {
        if (totalPrice != null) {
            throw new IllegalStateException("The price of booking " + id + " is already fixed");
        }
        this.totalPrice = total.rounded();
    }

    public Money getTotalPrice() {
        return totalPrice == null ? Money.zero() : totalPrice;
    }

    public void recordPayment(PaymentRecord record) {
        this.payment = record;
    }

    public void recordRefund(Money amount) {
        this.refundedAmount = amount.rounded();
    }

    public Optional<PaymentRecord> getPayment() {
        return Optional.ofNullable(payment);
    }

    public Money getRefundedAmount() {
        return refundedAmount;
    }

    // ------------------------------------------------------------------ getters

    public int nights() {
        return period.nights();
    }

    public String getId() {
        return id;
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

    public BookingExtras getExtras() {
        return extras;
    }

    @Override
    public String toString() {
        return id + " | " + getStatus() + " | " + guest.getName() + " | room " + room.getNumber()
                + " (" + room.typeName() + ") | " + period + " (" + nights() + " nights) | "
                + extras + " | total " + getTotalPrice()
                + (payment == null ? "" : " | paid " + payment)
                + (refundedAmount.isPositive() ? " | refunded " + refundedAmount : "");
    }

    // ================================================================== Builder

    /**
     * «Builder», static nested in Booking: many optional extras, one validating build().
     * It is the only way to create a Booking, because the Booking constructor is private.
     */
    public static class BookingBuilder {

        private Guest guest;
        private Room room;
        private LocalDate checkIn;
        private LocalDate checkOut;
        private boolean extraBed;
        private boolean airportPickup;
        private boolean lateCheckout;
        private String specialRequests = "";

        public BookingBuilder forGuest(Guest guest) {
            this.guest = guest;
            return this;
        }

        public BookingBuilder inRoom(Room room) {
            this.room = room;
            return this;
        }

        public BookingBuilder from(LocalDate checkIn) {
            this.checkIn = checkIn;
            return this;
        }

        public BookingBuilder to(LocalDate checkOut) {
            this.checkOut = checkOut;
            return this;
        }

        public BookingBuilder withExtraBed() {
            this.extraBed = true;
            return this;
        }

        public BookingBuilder withAirportPickup() {
            this.airportPickup = true;
            return this;
        }

        public BookingBuilder withLateCheckout() {
            this.lateCheckout = true;
            return this;
        }

        public BookingBuilder withSpecialRequests(String text) {
            this.specialRequests = text == null ? "" : text;
            return this;
        }

        /** Validates required fields and date rules, then creates the booking. */
        public Booking build() {
            if (guest == null) throw new InvalidBookingException("A booking needs a guest");
            if (room == null) throw new InvalidBookingException("A booking needs a room");
            DateRange.of(checkIn, checkOut);   // throws if missing or check-out is not after check-in
            return new Booking(this);
        }

        // read-only access (used by the Booking constructor and by callers that inspect the draft)
        public Guest getGuest() {
            return guest;
        }

        public Room getRoom() {
            return room;
        }

        public LocalDate getCheckIn() {
            return checkIn;
        }

        public LocalDate getCheckOut() {
            return checkOut;
        }

        public boolean hasExtraBed() {
            return extraBed;
        }

        public boolean hasAirportPickup() {
            return airportPickup;
        }

        public boolean hasLateCheckout() {
            return lateCheckout;
        }

        public String getSpecialRequests() {
            return specialRequests;
        }
    }
}
