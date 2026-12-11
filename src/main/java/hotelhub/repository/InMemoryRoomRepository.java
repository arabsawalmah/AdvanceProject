package hotelhub.repository;

import hotelhub.model.Room;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> store = new LinkedHashMap<>();

    @Override
    public void save(Room r) {
        store.put(r.getNumber(), r);
    }

    @Override
    public Optional<Room> findByNumber(String number) {
        return Optional.ofNullable(store.get(number));
    }

    @Override
    public List<Room> findAll() {
        return List.copyOf(store.values());
    }
}
