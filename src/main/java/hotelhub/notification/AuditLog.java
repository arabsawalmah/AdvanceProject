package hotelhub.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Append-only audit log: booking events and every executed / undone / redone command. */
public class AuditLog {

    private final List<AuditEntry> entries = new ArrayList<>();

    public void record(String msg) {
        entries.add(new AuditEntry(entries.size() + 1, msg));
    }

    public List<AuditEntry> entries() {
        return Collections.unmodifiableList(entries);
    }
}
