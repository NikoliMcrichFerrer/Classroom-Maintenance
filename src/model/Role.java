package model;

/**
 * The five account types. The sign-in screen groups the three maintenance roles under one
 * "Maintenance Staff" button; the account itself decides which one you are.
 */
public enum Role {
    GENERAL_MAINTENANCE("Maintenance Staff · General"),
    ICT_MAINTENANCE("Maintenance Staff · ICT"),
    MAINTENANCE_STAFF("Maintenance Staff"),
    EDUCATOR("Educator"),
    STUDENT("Student");

    private final String label;
    Role(String label) { this.label = label; }
    @Override public String toString() { return label; }
}