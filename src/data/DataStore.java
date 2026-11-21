package data;

import model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * The ONLY class that reads/writes files. Everyone gets data through DataStore.get().
 * Data lives in plain text files under ./data so you can open them and debug.
 * Every add/update/delete saves to disk automatically and writes a Recent activity line.
 *
 * To reset to fresh sample data: close the app and delete the ./data folder.
 */
public class DataStore {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path PHOTO_DIR = DATA_DIR.resolve("photos");
    private static final Path USERS_FILE = DATA_DIR.resolve("users.txt");
    private static final Path ISSUES_FILE = DATA_DIR.resolve("issues.txt");
    private static final Path CHECKLIST_FILE = DATA_DIR.resolve("checklists.txt");
    private static final Path CHECKLIST_ITEMS_FILE = DATA_DIR.resolve("checklist_items.txt");
    private static final Path ACTIVITY_FILE = DATA_DIR.resolve("activity.txt");
    private static final String SEP = "\t";

    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<Issue> issues = new ArrayList<>();
    private final List<ChecklistEntry> checklists = new ArrayList<>();
    private final List<String> checklistItems = new ArrayList<>();
    private final List<ActivityEntry> activity = new ArrayList<>();
    private int nextIssueId = 1;

    public static DataStore get() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    private DataStore() {
        try {
            Files.createDirectories(PHOTO_DIR);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        boolean firstRun = !Files.exists(USERS_FILE);
        load();
        if (firstRun) seedSampleData();
    }

    // ---------------- Users ----------------

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password)) return u;
        }
        return null;
    }

    public List<User> getUsers() { return Collections.unmodifiableList(users); }

    /** Full name for a username, or the username itself if unknown. */
    public String displayName(String username) {
        for (User u : users) if (u.getUsername().equalsIgnoreCase(username)) return u.getFullName();
        return username;
    }

    // ---------------- Issues (Gian / Nikoli / Frank) ----------------

    /** Returns a copy; modifying the list won't change stored data. */
    public List<Issue> getIssues() { return new ArrayList<>(issues); }

    public Issue findIssueById(int id) {
        for (Issue i : issues) if (i.getId() == id) return i;
        return null;
    }

    /** Pass id 0; the real id is assigned here. */
    public Issue addIssue(Issue issue) {
        issue.withId(nextIssueId++);
        issues.add(issue);
        saveIssues();
        log(issue.getRoom() + " · New report. Priority set to " + issue.getUrgency() + " automatically.");
        return issue;
    }

    /**
     * Call after changing an Issue's fields through its setters.
     * @param whatChanged short text for the activity feed, e.g. "Marked as fixed by General Maintenance."
     */
    public void updateIssue(Issue issue, String whatChanged) {
        saveIssues();
        log(issue.getRoom() + " · " + whatChanged);
    }

    public boolean deleteIssue(int id) {
        Issue i = findIssueById(id);
        if (i == null) return false;
        issues.remove(i);
        saveIssues();
        log(i.getRoom() + " · Report #" + id + " deleted.");
        return true;
    }

    /**
     * Copies a chosen image into data/photos and returns the path to store on the Issue/ChecklistEntry.
     * Copying matters: if you store the original path, the photo breaks on another laptop.
     */
    public String importPhoto(File source) throws IOException {
        String name = System.currentTimeMillis() + "_" + source.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        Path target = PHOTO_DIR.resolve(name);
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }

    // ---------------- Checklists (Jilian) ----------------

    public List<ChecklistEntry> getChecklists() { return new ArrayList<>(checklists); }

    public void addChecklist(ChecklistEntry entry) {
        checklists.add(entry);
        saveChecklists();
        log(entry.getRoom() + " · Checklist submitted (" + entry.getDoneCount() + " of "
                + entry.getResults().size() + " done).");
    }

    /** The tasks shown on the Room checklist screen, in order. */
    public List<String> getChecklistItems() { return new ArrayList<>(checklistItems); }

    /** Replace the task list (for the optional Edit / + Add item buttons). */
    public void setChecklistItems(List<String> items) {
        checklistItems.clear();
        for (String s : items) if (s != null && !s.isBlank()) checklistItems.add(clean(s.trim()));
        writeLines(CHECKLIST_ITEMS_FILE, checklistItems);
    }

    // ---------------- Activity feed (Frank) ----------------

    /** Newest first. */
    public List<ActivityEntry> getActivity() {
        List<ActivityEntry> copy = new ArrayList<>(activity);
        Collections.reverse(copy);
        return copy;
    }

    private void log(String message) {
        activity.add(new ActivityEntry(LocalDateTime.now(), message));
        List<String> lines = new ArrayList<>();
        for (ActivityEntry a : activity) lines.add(join(a.getTime().toString(), a.getMessage()));
        writeLines(ACTIVITY_FILE, lines);
    }

    // ---------------- Sample data (first run only) ----------------

    private void seedSampleData() {
        users.add(new User("admin", "admin123", "General Maintenance Head", Role.GENERAL_MAINTENANCE));
        users.add(new User("ict", "ict123", "ICT Technician", Role.ICT_MAINTENANCE));
        users.add(new User("staff", "staff123", "Maintenance Staff", Role.MAINTENANCE_STAFF));
        users.add(new User("teacher", "teacher123", "Sample Educator", Role.EDUCATOR));
        users.add(new User("student", "student123", "Sample Student", Role.STUDENT));
        saveUsers();

        // The first four are from the project requirements; the rest are from the Figma design.
        setChecklistItems(Arrays.asList(
                "Windows closed",
                "Chairs stacked",
                "Floor tidy",
                "No appliances left plugged in",
                "Whiteboard erased and markers returned",
                "Trash bins emptied"));

        LocalDate today = LocalDate.now();
        seedIssue("Room 304", Category.OUTLET, "Outlet sparking near the whiteboard", IssueStatus.OPEN, "teacher", today);
        seedIssue("Room 212", Category.CEILING_FAN, "E-fan will not turn on", IssueStatus.OPEN, "student", today.minusDays(1));
        seedIssue("Computer Lab 2", Category.ICT_EQUIPMENT, "Projector is not working", IssueStatus.IN_PROGRESS, "teacher", today.minusDays(1));
        seedIssue("Room 108", Category.LIGHT, "Two lights keep flickering", IssueStatus.OPEN, "student", today.minusDays(2));
        seedIssue("Room 115", Category.CLEANLINESS, "Floor not mopped after lab class", IssueStatus.OPEN, "student", today.minusDays(2));
        seedIssue("Room 220", Category.CHAIR_OR_DESK, "Armrest is loose on three chairs", IssueStatus.IN_PROGRESS, "teacher", today.minusDays(3));
        seedIssue("Room 301", Category.LIGHT, "Broken light bulb", IssueStatus.FIXED, "student", today.minusDays(4));
    }

    private void seedIssue(String room, Category c, String problem, IssueStatus s, String by, LocalDate date) {
        Urgency u = PriorityRules.evaluate(c, problem, "").urgency;
        addIssue(new Issue(0, room, c, problem, "", u, "", s, by, date));
    }

    // ---------------- File I/O ----------------

    private void load() {
        for (String[] f : readLines(USERS_FILE)) {
            users.add(new User(f[0], f[1], f[2], Role.valueOf(f[3])));
        }
        for (String[] f : readLines(ISSUES_FILE)) {
            Issue i = new Issue(Integer.parseInt(f[0]), f[1], Category.valueOf(f[2]), f[3], f[4],
                    Urgency.valueOf(f[5]), f[6], IssueStatus.valueOf(f[7]), f[8], LocalDate.parse(f[9]));
            issues.add(i);
            nextIssueId = Math.max(nextIssueId, i.getId() + 1);
        }
        for (String[] f : readLines(CHECKLIST_FILE)) {
            Map<String, Boolean> results = new LinkedHashMap<>();
            if (!f[1].isEmpty()) {
                for (String pair : f[1].split(";")) {
                    int eq = pair.lastIndexOf('=');
                    results.put(pair.substring(0, eq), Boolean.parseBoolean(pair.substring(eq + 1)));
                }
            }
            checklists.add(new ChecklistEntry(f[0], results, f[2], f[3], f[4], LocalDateTime.parse(f[5])));
        }
        for (String[] f : readLines(CHECKLIST_ITEMS_FILE)) checklistItems.add(f[0]);
        for (String[] f : readLines(ACTIVITY_FILE)) activity.add(new ActivityEntry(LocalDateTime.parse(f[0]), f[1]));
    }

    private void saveUsers() {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(join(u.getUsername(), u.getPassword(), u.getFullName(), u.getRole().name()));
        writeLines(USERS_FILE, lines);
    }

    private void saveIssues() {
        List<String> lines = new ArrayList<>();
        for (Issue i : issues) {
            lines.add(join(String.valueOf(i.getId()), i.getRoom(), i.getCategory().name(), i.getProblem(),
                    i.getDescription(), i.getUrgency().name(), i.getPhotoPath(), i.getStatus().name(),
                    i.getReportedBy(), i.getDateReported().toString()));
        }
        writeLines(ISSUES_FILE, lines);
    }

    private void saveChecklists() {
        List<String> lines = new ArrayList<>();
        for (ChecklistEntry c : checklists) {
            StringJoiner results = new StringJoiner(";");
            for (Map.Entry<String, Boolean> e : c.getResults().entrySet()) {
                results.add(e.getKey().replace(";", ",").replace("=", "-") + "=" + e.getValue());
            }
            lines.add(join(c.getRoom(), results.toString(), c.getNotes(), c.getPhotoPath(),
                    c.getSubmittedBy(), c.getDateSubmitted().toString()));
        }
        writeLines(CHECKLIST_FILE, lines);
    }

    private static String clean(String s) {
        // tabs/newlines would break the file format, so flatten them
        return s == null ? "" : s.replace("\t", " ").replace("\r", " ").replace("\n", " ");
    }

    private static String join(String... fields) {
        StringJoiner sj = new StringJoiner(SEP);
        for (String f : fields) sj.add(clean(f));
        return sj.toString();
    }

    private static List<String[]> readLines(Path file) {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) return rows;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) rows.add(line.split(SEP, -1));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
        return rows;
    }

    private static void writeLines(Path file, List<String> lines) {
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}