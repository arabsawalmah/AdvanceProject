package hotelhub.repository;

import hotelhub.model.HousekeepingTask;

import java.util.List;

public interface HousekeepingTaskRepository {

    void save(HousekeepingTask t);

    List<HousekeepingTask> findAll();

    void delete(String id);
}
