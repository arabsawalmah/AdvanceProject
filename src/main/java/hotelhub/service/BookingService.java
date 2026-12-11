package hotelhub.service;

import hotelhub.model.Booking.BookingBuilder;
import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventPublisher;
import hotelhub.event.BookingEventType;
import hotelhub.exception.NotFoundException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Money;
import hotelhub.model.Room;
import hotelhub.pricing.PricingContext;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.state.CheckedInState;
import hotelhub.state.ConfirmedState;
import hotelhub.state.PendingState;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Coordinates booking use cases (Builder director, Command receiver).
 * The booking's State decides what is allowed; this class loads, saves and publishes events.
 */
public class BookingService {

    /** Bookings in these statuses no longer hold their room. */
    private static final Set<BookingStatus> RELEASES_ROOM = EnumSet.of(BookingStatus.CANCELLED, BookingStatus.NO_SHOW);

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final PricingService pricing;
    private final PriceCalculatorFactory calculators;
    private final PaymentService payments;
    private final RefundService refunds;
    private final BookingEventPublisher publisher;
    private final Clock clock;

    public BookingService(BookingRepository bookings, RoomRepository rooms, PricingService pricing,
                          PriceCalculatorFactory calculators, PaymentService payments, RefundService refunds,
                          BookingEventPublisher publisher, Clock clock) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.pricing = pricing;
        this.calculators = calculators;
        this.payments = payments;
        this.refunds = refunds;
        this.publisher = publisher;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ create

    public Booking createBooking(BookingBuilder b) {
        Booking booking = b.build();
        Room room = booking.getRoom();
        room.assertBookable();
        assertRoomFree(room, booking.getPeriod());
        PricingContext ctx = new PricingContext(booking.getGuest(), room, booking.getPeriod());
        booking.assignPrice(pricing.calculateTotal(ctx, calculators.forExtras(booking.getExtras())));
        bookings.save(booking);
        publish(booking, BookingEventType.CREATED, "Total " + booking.getTotalPrice());
        return booking;
    }

    /** Undo of create: only while nothing has been paid. */
    public void removeBooking(String id) {
        Booking booking = find(id);
        if (booking.getPayment().isPresent()) {
            throw new UndoNotAllowedException("Booking " + id
                    + " has already been paid; cancel it instead of undoing its creation");
        }
        bookings.delete(id);
        publish(booking, BookingEventType.UNDONE, BookingEventType.CREATED.name());
    }

    // ------------------------------------------------------------------ pay

    /** If the provider declines, PaymentDeclinedException propagates and the booking stays PENDING. */
    public void pay(String id) {
        Booking booking = find(id);
        booking.pay(payments);
        bookings.save(booking);
        publish(booking, BookingEventType.CONFIRMED, "Paid " + booking.getPayment().orElseThrow());
    }

    // ------------------------------------------------------------------ check in / out

    public void checkIn(String id) {
        Booking booking = find(id);
        booking.checkIn(today());
        save(booking);
        publish(booking, BookingEventType.CHECKED_IN, "");
    }

    public void revertCheckIn(String id) {
        Booking booking = find(id);
        booking.setState(new ConfirmedState());
        booking.getRoom().markAvailable();
        save(booking);
        publish(booking, BookingEventType.UNDONE, BookingEventType.CHECKED_IN.name());
    }

    public void checkOut(String id) {
        Booking booking = find(id);
        booking.checkOut();
        save(booking);
        publish(booking, BookingEventType.CHECKED_OUT, "");
    }

    public void revertCheckOut(String id) {
        Booking booking = find(id);
        booking.getRoom().restoreOccupied();   // checked first: refuses if the room was already cleaned
        booking.setState(new CheckedInState());
        save(booking);
        publish(booking, BookingEventType.UNDONE, BookingEventType.CHECKED_OUT.name());
    }

    // ------------------------------------------------------------------ cancel / no-show

    /** The State checks that cancelling is allowed; then the refund Strategy decides the amount. */
    public Money cancel(String id) {
        Booking booking = find(id);
        booking.cancel(today());
        Money refund = refunds.calculateRefund(booking);
        bookings.save(booking);
        publish(booking, BookingEventType.CANCELLED, "Refund " + refund);
        if (refund.isPositive()) {
            payments.refund(booking.getPayment().orElseThrow(), refund);
            booking.recordRefund(refund);
            bookings.save(booking);
            publish(booking, BookingEventType.REFUNDED, refund + " paid back via "
                    + booking.getPayment().orElseThrow().getProviderName());
        }
        return refund;
    }

    /** Undo of cancel: only if no refund has been paid. */
    public void revertCancel(String id) {
        Booking booking = find(id);
        if (booking.getRefundedAmount().isPositive()) {
            throw new UndoNotAllowedException("The cancellation of booking " + id + " cannot be undone: a refund of "
                    + booking.getRefundedAmount() + " has already been paid back to the guest");
        }
        booking.setState(booking.getPayment().isPresent() ? new ConfirmedState() : new PendingState());
        bookings.save(booking);
        publish(booking, BookingEventType.UNDONE, BookingEventType.CANCELLED.name());
    }

    public void markNoShow(String id) {
        Booking booking = find(id);
        booking.markNoShow(today());
        bookings.save(booking);
        publish(booking, BookingEventType.NO_SHOW, "No refund");
    }

    // ------------------------------------------------------------------ queries

    public Booking find(String id) {
        return bookings.findById(id).orElseThrow(() -> new NotFoundException("No booking with id " + id));
    }

    public List<Booking> findAll() {
        return bookings.findAll();
    }

    public Room findRoom(String number) {
        return rooms.findByNumber(number).orElseThrow(() -> new NotFoundException("No room " + number));
    }

    public List<Room> listRooms() {
        return rooms.findAll();
    }

    // ------------------------------------------------------------------ helpers

    private void assertRoomFree(Room room, DateRange period) {
        bookings.findByRoom(room).stream()
                .filter(other -> !RELEASES_ROOM.contains(other.getStatus()))
                .filter(other -> other.getPeriod().overlaps(period))
                .findFirst()
                .ifPresent(other -> {
                    throw new RoomNotAvailableException("Room " + room.getNumber() + " is not available from "
                            + period.getCheckIn() + " to " + period.getCheckOut()
                            + " (already booked " + other.getPeriod() + ")");
                });
    }

    private void save(Booking booking) {
        bookings.save(booking);
        rooms.save(booking.getRoom());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private void publish(Booking booking, BookingEventType type, String note) {
        publisher.publish(new BookingEvent(booking, type, LocalDateTime.now(clock), note));
    }
}
