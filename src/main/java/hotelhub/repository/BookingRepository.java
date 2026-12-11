package hotelhub.repository;

import hotelhub.model.Booking;
import hotelhub.model.Room;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {

    void save(Booking b);

    Optional<Booking> findById(String id);

    List<Booking> findAll();

    List<Booking> findByRoom(Room r);

    void delete(String id);
}
