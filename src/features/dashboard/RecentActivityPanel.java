package features.dashboard;

import ui.PageHeader;
import ui.Placeholder;
import ui.Refreshable;
import ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * OWNER: Frank      Tab "Recent activity" (General Maintenance only).
 * Full-page version of the Recent activity card: every DataStore.get().getActivity() entry,
 * newest first, grouped by day ("Today", "Yesterday", "Nov 18"), in a scrollable Card.
 * Reuse the same row component you build for the small card on ReportedIssuesPanel.
 */
public class RecentActivityPanel extends JPanel implements Refreshable {
    public RecentActivityPanel() {
        super(new BorderLayout());
        add(new PageHeader("General maintenance", "Recent activity",
                "Every report, status change and checklist, newest first."), BorderLayout.NORTH);
        JPanel body = Theme.body();
        body.add(Placeholder.card("Frank", "Full activity feed.", "docs/ui-reference/04-reported-issues.png (right card)"),
                BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        // TODO (Frank)
    }
}