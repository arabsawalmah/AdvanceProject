package hotelhub.model;

/** Immutable set of optional extras chosen for a booking. */
public final class BookingExtras {

    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;

    public BookingExtras(boolean extraBed, boolean airportPickup, boolean lateCheckout,
                         String specialRequests) {
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests == null ? "" : specialRequests.trim();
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (extraBed) sb.append("extra bed, ");
        if (airportPickup) sb.append("airport pickup, ");
        if (lateCheckout) sb.append("late checkout, ");
        if (!specialRequests.isEmpty()) sb.append("requests: \"").append(specialRequests).append("\", ");
        return sb.length() == 0 ? "no extras" : sb.substring(0, sb.length() - 2);
    }
}
