package features.issues;

import model.Issue;

import javax.swing.*;
import java.awt.*;

/**
 * OWNER: Gian (EDIT + DELETE)      DESIGN: Edit / Mark fixed / Reopen / + Add report buttons
 *                                  in docs/ui-reference/04-reported-issues.png
 *
 * Frank's Reported issues table and your own "Your recent reports" call these methods.
 * DO NOT change the method names or parameters (Frank is coding against them).
 * Each returns true if something changed, so the caller knows to refresh.
 *
 * Every save must go through DataStore.get().updateIssue(issue, "short description") so the
 * Recent activity feed gets a line, e.g. "Marked as fixed by " + Session.getUser().getRole() + "."
 * Always check Permissions first and show a message if the user isn't allowed.
 */
public final class IssueActions {
    private IssueActions() {}

    /**
     * "+ Add report" button for maintenance. JDialog with the same form as ReportIncidentPanel.
     */
    public static boolean openAddDialog(Component parent) {
        return notBuilt(parent, "Add report dialog");
    }

    /**
     * JDialog with the form pre-filled.
     *  - Permissions.canEditDetails(user, issue): all fields editable, plus a Delete button.
     *  - else Permissions.canChangeStatus(user, issue): only a Status combo (Open / In progress / Fixed).
     *  - else: message "You can't edit this report."
     * If category/problem/description change, re-run PriorityRules.evaluate and update urgency.
     */
    public static boolean openEditDialog(Component parent, Issue issue) {
        return notBuilt(parent, "Edit dialog for report #" + issue.getId());
    }

    /** Only if Permissions.canDelete. ALWAYS confirm with JOptionPane.showConfirmDialog first. */
    public static boolean delete(Component parent, Issue issue) {
        return notBuilt(parent, "Delete report #" + issue.getId());
    }

    /** "Mark fixed" button. Only if Permissions.canChangeStatus. */
    public static boolean markFixed(Component parent, Issue issue) {
        return notBuilt(parent, "Mark fixed");
    }

    /** "Reopen" button on fixed issues. Only if Permissions.canChangeStatus. */
    public static boolean reopen(Component parent, Issue issue) {
        return notBuilt(parent, "Reopen");
    }

    // TODO (Gian): delete this once all methods above are built.
    private static boolean notBuilt(Component parent, String what) {
        JOptionPane.showMessageDialog(parent, what + " is not built yet (Gian).");
        return false;
    }
}