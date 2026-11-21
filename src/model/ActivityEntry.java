package model;

import java.time.LocalDateTime;

/** One line in the "Recent activity" feed. DataStore writes these automatically. */
public class ActivityEntry {
    private final LocalDateTime time;
    private final String message;

    public ActivityEntry(LocalDateTime time, String message) {
        this.time = time;
        this.message = message;
    }

    public LocalDateTime getTime() { return time; }
    public String getMessage() { return message; }
}