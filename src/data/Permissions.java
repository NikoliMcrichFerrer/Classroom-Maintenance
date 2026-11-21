package data;

import model.*;

/**
 * ALL "who can do what" rules live here. Do not hardcode role checks inside your panels;
 * call these methods instead, so the rules stay consistent and we change them in one place.
 *
 * Tabs per role (matches the Figma screens):
 *   Student / Educator  : Report an incident | Room checklist
 *   ICT / Maint. Staff  : All reports (only their categories)
 *   General Maintenance : All reports (+ stat cards & recent activity = the dashboard) | Checklist logs
 *
 *                     | Checklist | Report | Edit details     | Change status | Delete          | Sees issues
 *  General Maint.     |    -      |  yes   | any              | any           | any             | all
 *  ICT Maintenance    |    -      |  yes   | -                | ICT only      | -               | ICT only
 *  Maintenance Staff  |    -      |  yes   | -                | non-ICT only  | -               | non-ICT only
 *  Educator           |   yes     |  yes   | own, while OPEN  | -             | own, while OPEN | own
 *  Student            |   yes     |  yes   | own, while OPEN  | -             | own, while OPEN | own
 */

public final class Permissions {
    private Permissions() {}

    public static boolean isMaintenance(User u) {
        Role r = u.getRole();
        return r == Role.GENERAL_MAINTENANCE || r == Role.ICT_MAINTENANCE || r == Role.MAINTENANCE_STAFF;
    }

    public static boolean canSubmitChecklist(User u) { return !isMaintenance(u); }

    public static boolean canReportIssue(User u) { return true; }

    /** The "Report an incident" page is for room users; maintenance adds via "+ Add report". */
    public static boolean usesReportPage(User u) { return !isMaintenance(u); }

    public static boolean canViewReportedIssues(User u) { return isMaintenance(u); }

    /** Stat cards + Recent activity on the Reported issues page = the incident dashboard. */
    public static boolean canViewDashboard(User u) { return u.getRole() == Role.GENERAL_MAINTENANCE; }

    public static boolean canViewChecklistLogs(User u) { return u.getRole() == Role.GENERAL_MAINTENANCE; }

    /** Whether this user should see this issue at all (in lists / search). */
    public static boolean canView(User u, Issue i) {
        switch (u.getRole()) {
            case GENERAL_MAINTENANCE: return true;
            case ICT_MAINTENANCE:     return i.getCategory().isIct();
            case MAINTENANCE_STAFF:   return !i.getCategory().isIct();
            default:                  return isOwner(u, i);
        }
    }

    /** Full edit: room, category, problem, description, photo, date. */
    public static boolean canEditDetails(User u, Issue i) {
        if (u.getRole() == Role.GENERAL_MAINTENANCE) return true;
        return !isMaintenance(u) && isOwner(u, i) && i.getStatus() == IssueStatus.OPEN;
    }

    /** Open -> In progress -> Fixed, and Reopen. */
    public static boolean canChangeStatus(User u, Issue i) {
        switch (u.getRole()) {
            case GENERAL_MAINTENANCE: return true;
            case ICT_MAINTENANCE:     return i.getCategory().isIct();
            case MAINTENANCE_STAFF:   return !i.getCategory().isIct();
            default:                  return false;
        }
    }

    public static boolean canDelete(User u, Issue i) {
        if (u.getRole() == Role.GENERAL_MAINTENANCE) return true;
        return !isMaintenance(u) && isOwner(u, i) && i.getStatus() == IssueStatus.OPEN;
    }

    private static boolean isOwner(User u, Issue i) {
        return u.getUsername().equalsIgnoreCase(i.getReportedBy());
    }
}