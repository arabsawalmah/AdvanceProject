package hotelhub.notification;

import hotelhub.model.Email;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Prints e-mails to the console (no real mail server) and remembers what was sent. */
public class ConsoleEmailSender implements EmailSender {

    private final List<String> sent = new ArrayList<>();

    @Override
    public void send(Email to, String subject, String body) {
        String line = "to " + to + ": " + subject;
        sent.add(line);
        System.out.println("  [EMAIL " + line + "] " + body);
    }

    public List<String> sent() {
        return Collections.unmodifiableList(sent);
    }
}
