package hotelhub.service;

import hotelhub.model.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

/** Immutable monthly report. */
public final class Report {

    private final YearMonth month;
    private final long bookedRoomNights;
    private final long availableRoomNights;
    private final BigDecimal occupancyRate;
    private final Money revenue;

    public Report(YearMonth month, long bookedRoomNights, long availableRoomNights,
                  BigDecimal occupancyRate, Money revenue) {
        this.month = month;
        this.bookedRoomNights = bookedRoomNights;
        this.availableRoomNights = availableRoomNights;
        this.occupancyRate = occupancyRate;
        this.revenue = revenue;
    }

    public YearMonth getMonth() {
        return month;
    }

    public BigDecimal getOccupancyRate() {
        return occupancyRate;
    }

    public Money getRevenue() {
        return revenue;
    }

    public String format() {
        BigDecimal percent = occupancyRate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);
        return "HotelHub monthly report - " + month + System.lineSeparator()
                + "  Occupancy rate : " + percent + "% (" + bookedRoomNights + " of "
                + availableRoomNights + " room-nights)" + System.lineSeparator()
                + "  Revenue        : " + revenue + System.lineSeparator();
    }
}
