package hotelhub.repository;

import hotelhub.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    void save(Room r);

    Optional<Room> findByNumber(String number);

    List<Room> findAll();
}
