package model;

public enum IssueStatus {
    OPEN("Open"), IN_PROGRESS("In progress"), FIXED("Fixed");

    private final String label;
    IssueStatus(String label) { this.label = label; }
    @Override public String toString() { return label; }
}