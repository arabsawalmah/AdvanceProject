package hotelhub.service;

import hotelhub.exception.NotFoundException;
import hotelhub.model.HousekeepingTask;
import hotelhub.model.Room;
import hotelhub.repository.HousekeepingTaskRepository;
import hotelhub.repository.RoomRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class HousekeepingService {

    private final HousekeepingTaskRepository tasks;
    private final RoomRepository rooms;
    private final Clock clock;
    private final AtomicInteger sequence = new AtomicInteger();

    public HousekeepingService(HousekeepingTaskRepository tasks, RoomRepository rooms, Clock clock) {
        this.tasks = tasks;
        this.rooms = rooms;
        this.clock = clock;
    }

    public HousekeepingTask createTaskFor(Room room) {
        HousekeepingTask task = new HousekeepingTask("T" + sequence.incrementAndGet(), room, LocalDate.now(clock));
        tasks.save(task);
        return task;
    }

    public void removeTaskFor(Room room) {
        tasks.findAll().stream()
                .filter(t -> !t.isCompleted())
                .filter(t -> t.getRoom().getNumber().equals(room.getNumber()))
                .forEach(t -> tasks.delete(t.getId()));
    }

    public List<HousekeepingTask> listTasks() {
        return tasks.findAll();
    }

    public void markCleaned(String taskId) {
        HousekeepingTask task = tasks.findAll().stream()
                .filter(t -> t.getId().equalsIgnoreCase(taskId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("No housekeeping task with id " + taskId));
        task.complete();
        Room room = task.getRoom();
        room.markAvailable();
        tasks.save(task);
        rooms.save(room);
    }
}
