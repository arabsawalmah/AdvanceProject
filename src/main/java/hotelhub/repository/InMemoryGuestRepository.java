package hotelhub.repository;

import hotelhub.model.Guest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryGuestRepository implements GuestRepository {

    private final Map<String, Guest> store = new LinkedHashMap<>();

    @Override
    public void save(Guest g) {
        store.put(g.getId(), g);
    }

    @Override
    public Optional<Guest> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Guest> findAll() {
        return List.copyOf(store.values());
    }
}
