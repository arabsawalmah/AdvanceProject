package hotelhub.model;

import java.util.Objects;
import java.util.Optional;

public class Guest {

    private final String id;
    private final String name;
    private final Email email;
    private final Optional<String> phone;
    private final MembershipLevel membership;

    public Guest(String id, String name, Email email, String phone, MembershipLevel membership) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
        this.phone = (phone == null || phone.isBlank()) ? Optional.empty() : Optional.of(phone.trim());
        this.membership = Objects.requireNonNull(membership);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public Optional<String> getPhone() {
        return phone;
    }

    public MembershipLevel getMembership() {
        return membership;
    }

    public boolean hasPhone() {
        return phone.isPresent();
    }

    @Override
    public String toString() {
        return id + " " + name + " <" + email + ">" + phone.map(p -> " " + p).orElse("")
                + " [" + membership + "]";
    }
}
