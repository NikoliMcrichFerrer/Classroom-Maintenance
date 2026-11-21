package model;

import java.time.LocalDate;

/** A reported incident. Owned by Gian (add/edit/delete), read by everyone else. */
public class Issue {
    private int id;                 // assigned by DataStore, never set it yourself
    private String room;            // e.g. "Room 304"
    private Category category;
    private String problem;         // short title, e.g. "Ceiling fan will not turn on"
    private String description;
    private Urgency urgency;        // normally from PriorityRules.evaluate(...)
    private String photoPath;       // path from DataStore.importPhoto(...), or "" if none
    private IssueStatus status;
    private String reportedBy;      // username
    private LocalDate dateReported;

    public Issue(int id, String room, Category category, String problem, String description, Urgency urgency,
                 String photoPath, IssueStatus status, String reportedBy, LocalDate dateReported) {
        this.id = id;
        this.room = room;
        this.category = category;
        this.problem = problem;
        this.description = description;
        this.urgency = urgency;
        this.photoPath = photoPath == null ? "" : photoPath;
        this.status = status;
        this.reportedBy = reportedBy;
        this.dateReported = dateReported;
    }

    public int getId() { return id; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public String getProblem() { return problem; }
    public void setProblem(String problem) { this.problem = problem; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Urgency getUrgency() { return urgency; }
    public void setUrgency(Urgency urgency) { this.urgency = urgency; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath == null ? "" : photoPath; }
    public IssueStatus getStatus() { return status; }
    public void setStatus(IssueStatus status) { this.status = status; }
    public String getReportedBy() { return reportedBy; }
    public LocalDate getDateReported() { return dateReported; }
    public void setDateReported(LocalDate dateReported) { this.dateReported = dateReported; }

    /** Used only by DataStore when assigning a new id. */
    public Issue withId(int newId) { this.id = newId; return this; }
}