package model;

/**
 * Issue categories, matching the Figma "Report an incident" screen.
 * isIct() decides whether ICT Maintenance or Maintenance Staff handles it.
 * defaultUrgency is the starting priority before keyword rules (see PriorityRules).
 */

public enum Category {
    CEILING_FAN("Ceiling fan", "Fans and e-fans", false, Urgency.MEDIUM),
    LIGHT("Light", "Bulbs and switches", false, Urgency.MEDIUM),
    CHAIR_OR_DESK("Chair or desk", "Broken or loose", false, Urgency.LOW),
    OUTLET("Outlet", "Sockets and wiring", false, Urgency.HIGH),
    CLEANLINESS("Cleanliness", "Dirty room or trash", false, Urgency.LOW),
    ICT_EQUIPMENT("ICT equipment", "Projector, PC, Wi-Fi", true, Urgency.HIGH);

    private final String label;
    private final String hint;
    private final boolean ict;
    private final Urgency defaultUrgency;

    Category(String label, String hint, boolean ict, Urgency defaultUrgency) {
        this.label = label;
        this.hint = hint;
        this.ict = ict;
        this.defaultUrgency = defaultUrgency;
    }

    public String getLabel() { return label; }
    public String getHint() { return hint; }
    public boolean isIct() { return ict; }
    public Urgency getDefaultUrgency() { return defaultUrgency; }
    @Override public String toString() { return label; }
}