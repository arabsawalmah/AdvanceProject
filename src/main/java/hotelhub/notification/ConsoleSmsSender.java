package hotelhub.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Prints SMS messages to the console (no real SMS gateway) and remembers what was sent. */
public class ConsoleSmsSender implements SmsSender {

    private final List<String> sent = new ArrayList<>();

    @Override
    public void send(String phone, String text) {
        String line = "to " + phone + ": " + text;
        sent.add(line);
        System.out.println("  [SMS " + line + "]");
    }

    public List<String> sent() {
        return Collections.unmodifiableList(sent);
    }
}
