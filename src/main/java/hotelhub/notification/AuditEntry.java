package hotelhub.notification;

/** One immutable line of the audit log. */
public record AuditEntry(int sequence, String message) {

    @Override
    public String toString() {
        return String.format("#%03d %s", sequence, message);
    }
}
