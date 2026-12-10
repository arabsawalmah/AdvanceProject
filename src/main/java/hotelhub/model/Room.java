package hotelhub.model;

import hotelhub.exception.RoomNotAvailableException;

/**
 * Abstract room ("Product" of the Factory Method).
 * Each subclass knows its own charges, so no code ever switches on the room type.
 */
public abstract class Room {

    private final String number;
    private RoomStatus status;

    protected Room(String number, RoomStatus status) {
        this.number = number;
        this.status = status;
    }

    public String getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    /** Charge per night, including per-night services (breakfast, butler). */
    public abstract Money nightlyCharge();

    /** Charge once per booking (e.g. the Suite welcome basket). */
    public abstract Money oneTimeCharge();

    public abstract String typeName();

    public Money roomCharge(int nights) {
        return nightlyCharge().times(nights).plus(oneTimeCharge());
    }

    /** Rooms under maintenance cannot be booked. */
    public void assertBookable() {
        if (status == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException(
                    "Room " + number + " is under MAINTENANCE and cannot be booked");
        }
    }

    /** A guest can only move into an AVAILABLE room (a DIRTY room must be cleaned first). */
    public void assertCheckInAllowed() {
        if (status != RoomStatus.AVAILABLE) {
            throw new RoomNotAvailableException(
                    "Room " + number + " is " + status + " and cannot be checked into"
                            + (status == RoomStatus.DIRTY ? " until it is cleaned" : ""));
        }
    }

    public void markOccupied() {
        status = RoomStatus.OCCUPIED;
    }

    /**
     * Undo of a check-out: puts a DIRTY room back to OCCUPIED.
     * Unlike a normal check-in it skips {@link #assertCheckInAllowed()} (the guest never left),
     * but it only works while the room is still DIRTY, i.e. before housekeeping cleaned it.
     */
    public void restoreOccupied() {
        if (status != RoomStatus.DIRTY) {
            throw new RoomNotAvailableException(
                    "Room " + number + " is " + status + ", not DIRTY: the check-out can only be undone"
                            + " before the room is cleaned");
        }
        status = RoomStatus.OCCUPIED;
    }

    public void markDirty() {
        status = RoomStatus.DIRTY;
    }

    public void markAvailable() {
        status = RoomStatus.AVAILABLE;
    }

    public void markMaintenance() {
        status = RoomStatus.MAINTENANCE;
    }

    @Override
    public String toString() {
        return "Room " + number + " (" + typeName() + ", " + status + ")";
    }
}
