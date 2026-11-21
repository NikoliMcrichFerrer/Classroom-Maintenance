package model;

/** Priority levels. Order matters: LOW < MEDIUM < HIGH < CRITICAL (used for sorting). */
public enum Urgency {
    LOW("Low", "Cosmetic or comfort issue. Class is not affected."),
    MEDIUM("Medium", "Makes the room harder or less comfortable to use."),
    HIGH("High", "Disrupts the class. Needs repair soon."),
    CRITICAL("Critical", "Safety risk. Fix first.");

    private final String label;
    private final String meaning;
    Urgency(String label, String meaning) { this.label = label; this.meaning = meaning; }
    public String getMeaning() { return meaning; }
    
    /** 1..4, for "Level 2 of 4" in the priority preview. */
    public int getLevel() { return ordinal() + 1; }
    @Override public String toString() { return label; }
}