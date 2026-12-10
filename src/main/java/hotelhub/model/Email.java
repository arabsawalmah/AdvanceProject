package hotelhub.model;

import hotelhub.exception.InvalidEmailException;

import java.util.regex.Pattern;

/** Immutable, validated e-mail address. */
public final class Email {

    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    public static Email of(String value) {
        if (value == null || !FORMAT.matcher(value.trim()).matches()) {
            throw new InvalidEmailException(value);
        }
        return new Email(value.trim());
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o != null && o.getClass() == Email.class && value.equalsIgnoreCase(((Email) o).value);
    }

    @Override
    public int hashCode() {
        return value.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
