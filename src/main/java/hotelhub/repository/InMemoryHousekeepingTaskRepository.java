package hotelhub.repository;

import hotelhub.model.HousekeepingTask;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {

    private final Map<String, HousekeepingTask> store = new LinkedHashMap<>();

    @Override
    public void save(HousekeepingTask t) {
        store.put(t.getId(), t);
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }
}
