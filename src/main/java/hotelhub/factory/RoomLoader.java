package hotelhub.factory;

import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.repository.RoomRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads rooms.txt (format TYPE;NUMBER[;STATUS]) and creates each room through
 * the factory registered for its TYPE. Adding a room type never changes this class.
 */
public class RoomLoader {

    private final RoomFactoryRegistry registry;
    private final RoomRepository repository;

    public RoomLoader(RoomFactoryRegistry registry, RoomRepository repository) {
        this.registry = registry;
        this.repository = repository;
    }

    public List<Room> loadFrom(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read rooms file " + path.toAbsolutePath(), e);
        }
        List<Room> rooms = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split(";");
            String type = parts[0].trim();
            String number = parts[1].trim();
            RoomStatus status = parts.length > 2
                    ? RoomStatus.valueOf(parts[2].trim().toUpperCase())
                    : RoomStatus.AVAILABLE;
            Room room = registry.get(type).create(number, status);
            repository.save(room);
            rooms.add(room);
        }
        return List.copyOf(rooms);
    }
}
