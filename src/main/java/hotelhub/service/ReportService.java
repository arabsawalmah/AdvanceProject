package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.Money;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Occupancy rate = booked room-nights ÷ (number of rooms × days in the month).
 * Revenue = sum of totals of CONFIRMED, CHECKED_IN and CHECKED_OUT bookings, minus refunds.
 * A booking belongs to the month of its check-in date (for revenue); for occupancy,
 * only the nights that fall inside the month are counted.
 */
public class ReportService {

    private static final Set<BookingStatus> REVENUE_STATUSES =
            EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN, BookingStatus.CHECKED_OUT);

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final ReportExporter exporter;

    public ReportService(BookingRepository bookings, RoomRepository rooms, ReportExporter exporter) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.exporter = exporter;
    }

    public BigDecimal occupancyRate(YearMonth month) {
        long available = availableRoomNights(month);
        if (available == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(bookedRoomNights(month))
                .divide(BigDecimal.valueOf(available), 4, RoundingMode.HALF_UP);
    }

    public Money revenue(YearMonth month) {
        List<Booking> inMonth = bookings.findAll().stream()
                .filter(b -> YearMonth.from(b.getPeriod().getCheckIn()).equals(month))
                .toList();
        Money totals = inMonth.stream()
                .filter(b -> REVENUE_STATUSES.contains(b.getStatus()))
                .map(Booking::getTotalPrice)
                .reduce(Money.zero(), Money::plus);
        Money refunds = inMonth.stream()
                .map(Booking::getRefundedAmount)
                .reduce(Money.zero(), Money::plus);
        return totals.minus(refunds).rounded();
    }

    public Report monthlyReport(YearMonth month) {
        return new Report(month, bookedRoomNights(month), availableRoomNights(month),
                occupancyRate(month), revenue(month));
    }

    public void export(Report report, Path path) {
        exporter.export(report, path);
    }

    private long bookedRoomNights(YearMonth month) {
        long nights = 0;
        for (Booking b : bookings.findAll()) {
            if (!REVENUE_STATUSES.contains(b.getStatus())) {
                continue;
            }
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                LocalDate date = month.atDay(day);
                if (b.getPeriod().contains(date)) {
                    nights++;
                }
            }
        }
        return nights;
    }

    private long availableRoomNights(YearMonth month) {
        return (long) rooms.findAll().size() * month.lengthOfMonth();
    }
}
