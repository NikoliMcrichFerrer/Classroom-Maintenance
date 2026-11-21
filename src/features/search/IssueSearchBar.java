package features.search;

import model.Issue;
import model.Urgency;
import ui.Placeholder;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * OWNER: Nikoli (SEARCH)      DESIGN: the top of the table card in docs/ui-reference/04-reported-issues.png
 *
 * A reusable component that Frank places above his table. Contains:
 *  - Search box: TextInput "Search by room, problem or category" (DocumentListener -> fire change).
 *  - Sort toggle: "Priority order" | "Report date" (two RoundButtons, one setSelected).
 *  - Row "Show": filter chips All / Critical / High / Medium / Low (RoundButton.secondary(..).pill()).
 *  - Right side text: "Showing X of Y reports" via setCounts(x, y), which Frank calls.
 *
 * DO NOT change the public methods below (Frank is coding against them).
 * Whenever the keyword, chip or sort changes, call fireChange().
 */
public class IssueSearchBar extends JPanel {
    private Runnable onChange = () -> { };

    public IssueSearchBar() {
        super(new BorderLayout());
        setOpaque(false);
        // TODO (Nikoli): replace this placeholder with the real search bar.
        add(Placeholder.card("Nikoli", "Search box, sort toggle and priority chips.",
                "docs/ui-reference/04-reported-issues.png"), BorderLayout.CENTER);
    }

    /** Frank calls this once: bar.onChange(() -> reloadTable()); */
    public void onChange(Runnable r) { onChange = r; }

    protected void fireChange() { onChange.run(); }

    /** Frank passes all visible issues in, gets the filtered + sorted list back. */
    public List<Issue> apply(List<Issue> issues) {
        return IssueFilter.apply(issues, getKeyword(), getUrgencyFilter(), getSort());
    }

    /** Updates the "Showing X of Y reports" text. */
    public void setCounts(int shown, int total) {
        // TODO (Nikoli)
    }

    public String getKeyword() { return ""; }                       // TODO (Nikoli)
    public Urgency getUrgencyFilter() { return null; }              // TODO (Nikoli): null means "All"
    public IssueFilter.Sort getSort() { return IssueFilter.Sort.PRIORITY; } // TODO (Nikoli)
}