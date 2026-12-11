package hotelhub.service;

import hotelhub.exception.InvalidBookingException;
import hotelhub.exception.NotFoundException;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.MembershipLevel;
import hotelhub.repository.GuestRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class GuestService {

    private final GuestRepository guests;
    private final AtomicInteger sequence = new AtomicInteger();

    public GuestService(GuestRepository guests) {
        this.guests = guests;
    }

    /** @throws hotelhub.exception.InvalidEmailException if the e-mail is not valid */
    public Guest register(String name, String email, String phone, MembershipLevel level) {
        if (name == null || name.isBlank()) {
            throw new InvalidBookingException("Guest name is required");
        }
        Email validEmail = Email.of(email);
        Guest guest = new Guest("G" + sequence.incrementAndGet(), name.trim(), validEmail, phone, level);
        guests.save(guest);
        return guest;
    }

    public Guest find(String id) {
        return guests.findById(id).orElseThrow(() -> new NotFoundException("No guest with id " + id));
    }

    public List<Guest> findAll() {
        return guests.findAll();
    }
}
