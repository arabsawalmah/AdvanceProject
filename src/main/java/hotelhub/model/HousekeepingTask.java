package hotelhub.model;

import java.time.LocalDate;

public class HousekeepingTask {

    private final String id;
    private final Room room;
    private final LocalDate createdOn;
    private boolean completed;

    public HousekeepingTask(String id, Room room, LocalDate createdOn) {
        this.id = id;
        this.room = room;
        this.createdOn = createdOn;
    }

    public void complete() {
        completed = true;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCreatedOn() {
        return createdOn;
    }

    @Override
    public String toString() {
        return id + ": clean room " + room.getNumber() + " (created " + createdOn + ") - "
                + (completed ? "COMPLETED" : "OPEN");
    }
}
