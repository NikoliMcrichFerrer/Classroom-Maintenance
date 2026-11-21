package features.issues;

import ui.PageHeader;
import ui.Placeholder;
import ui.Refreshable;
import ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * OWNER: Gian (ADD)      DESIGN: docs/ui-reference/02-report-incident.png
 * Shown to Students and Educators.
 *
 * LAYOUT
 *  - Header is done (PageHeader below). Body = left Card "Incident details" (~60% width)
 *    and right column with two Cards: "Priority preview" and "Your recent reports".
 *
 * LEFT CARD "Incident details"
 *  - Room number (TextInput "e.g. Room 304") and Date of report (default LocalDate.now()) side by side.
 *  - Category: 6 buttons in a grid, one per model.Category, showing getLabel() and getHint().
 *    Use RoundButton.secondary(...) and setSelected(true) on the chosen one.
 *  - Problem (TextInput "e.g. Ceiling fan will not turn on"), Description (TextInput.area(..., 4)).
 *  - Photo: button + JFileChooser (FileNameExtensionFilter "jpg","jpeg","png").
 *    Call DataStore.get().importPhoto(file) and keep the returned path; show a small preview
 *    with Theme.loadImage(path, 160, 100).
 *  - Buttons: RoundButton.primary("Submit report"), RoundButton.secondary("Clear form").
 *
 * RIGHT CARD "Priority preview" (updates while typing; use a DocumentListener on problem/description)
 *  - PriorityRules.Result r = PriorityRules.evaluate(category, problem, description);
 *  - Big label r.urgency, "Level X of 4" (r.urgency.getLevel()), 4 bars, "Why: " + r.reason,
 *    then the 4 Urgency rows with getMeaning(), current one highlighted.
 *
 * RIGHT CARD "Your recent reports"
 *  - Last 3 issues where reportedBy == Session.getUser().getUsername(), each with Theme.statusPill(...).
 *  - Clicking one opens IssueActions.openEditDialog(this, issue) (edit/delete their own OPEN report).
 *
 * SUBMIT
 *  - Validate: room, category, problem required.
 *  - new Issue(0, room, category, problem, description, r.urgency, photoPath, IssueStatus.OPEN,
 *              Session.getUser().getUsername(), date) -> DataStore.get().addIssue(issue)
 *  - Success message with the new ID, clear the form, refresh "Your recent reports".
 *
 * TIP: put the form fields in their own class (e.g. IssueForm extends JPanel) so
 * IssueActions.openEditDialog can reuse it pre-filled. That's half of Edit done for free.
 */
public class ReportIncidentPanel extends JPanel implements Refreshable {
    public ReportIncidentPanel() {
        super(new BorderLayout());
        add(new PageHeader("Step 1 · Student and Educator", "Report an incident",
                "Describe the problem. The priority level is set automatically and shown on the right while you type."),
                BorderLayout.NORTH);
        JPanel body = Theme.body();
        body.add(Placeholder.card("Gian", "Incident details form, Priority preview and Your recent reports.",
                "docs/ui-reference/02-report-incident.png"), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        // TODO (Gian): reload "Your recent reports"
    }
}