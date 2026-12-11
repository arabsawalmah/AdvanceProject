package hotelhub.repository;

import hotelhub.model.Guest;

import java.util.List;
import java.util.Optional;

public interface GuestRepository {

    void save(Guest g);

    Optional<Guest> findById(String id);

    List<Guest> findAll();
}
