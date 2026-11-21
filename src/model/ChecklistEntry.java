package model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One submitted room checklist. Owned by Jilian.
 * results maps each checklist item (text) to whether it was ticked, in display order.
 */
public class ChecklistEntry {
    private final String room;
    private final Map<String, Boolean> results;
    private final String notes;
    private final String photoPath;
    private final String submittedBy;
    private final LocalDateTime dateSubmitted;

    public ChecklistEntry(String room, Map<String, Boolean> results, String notes, String photoPath,
                          String submittedBy, LocalDateTime dateSubmitted) {
        this.room = room;
        this.results = new LinkedHashMap<>(results);
        this.notes = notes == null ? "" : notes;
        this.photoPath = photoPath == null ? "" : photoPath;
        this.submittedBy = submittedBy;
        this.dateSubmitted = dateSubmitted;
    }

    public String getRoom() { return room; }
    public Map<String, Boolean> getResults() { return Collections.unmodifiableMap(results); }
    public String getNotes() { return notes; }
    public String getPhotoPath() { return photoPath; }
    public String getSubmittedBy() { return submittedBy; }
    public LocalDateTime getDateSubmitted() { return dateSubmitted; }

    public int getDoneCount() {
        int n = 0;
        for (boolean b : results.values()) if (b) n++;
        return n;
    }

    public boolean isComplete() { return getDoneCount() == results.size(); }
}