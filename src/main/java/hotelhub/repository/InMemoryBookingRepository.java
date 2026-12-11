package hotelhub.repository;

import hotelhub.model.Booking;
import hotelhub.model.Room;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> store = new LinkedHashMap<>();

    @Override
    public void save(Booking b) {
        store.put(b.getId(), b);
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public List<Booking> findByRoom(Room r) {
        return store.values().stream()
                .filter(b -> b.getRoom().getNumber().equals(r.getNumber()))
                .toList();
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }
}