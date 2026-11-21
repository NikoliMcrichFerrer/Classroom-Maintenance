package features.dashboard;

import features.search.IssueSearchBar;
import ui.PageHeader;
import ui.Placeholder;
import ui.Refreshable;
import ui.RoundButton;
import ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * OWNER: Frank (INCIDENT DASHBOARD)      DESIGN: docs/ui-reference/04-reported-issues.png
 * Shown to all three maintenance roles. The DASHBOARD parts (stat cards + Recent activity card)
 * only appear when Permissions.canViewDashboard(Session.getUser()) is true (General Maintenance).
 *
 * LAYOUT
 *  - Header is done, "+ Add report" button calls Gian's IssueActions.openAddDialog(this) then refresh().
 *  - Row of 4 stat cards (new Card().withTopStripe(Theme.MAROON)): OPEN, IN PROGRESS,
 *    CRITICAL NOT FIXED, FIXED. Eyebrow label + big number (Theme.heading(28)).
 *  - Left (~75%): Card holding Nikoli's IssueSearchBar on top and a JTable below.
 *  - Right (~25%): Card "Recent activity": DataStore.get().getActivity(), newest 6,
 *    date on the left ("Today", or "Nov 18"), message on the right.
 *
 * TABLE
 *  - Rows: DataStore.get().getIssues() filtered by Permissions.canView(user, issue),
 *          then searchBar.apply(rows). Call searchBar.setCounts(shown, total).
 *  - Columns: PRIORITY (Theme.urgencyPill), ROOM AND PROBLEM (room bold + problem below),
 *             CATEGORY, REPORTED (MMM d), STATUS (Theme.statusPill), ACTION.
 *  - Header row: Theme.MAROON background, white text (customize JTableHeader's renderer).
 *  - Pills in cells: a TableCellRenderer that returns Theme.urgencyPill(value) wrapped in a JPanel.
 *  - ACTION: simplest reliable approach is a MouseListener on the table that checks which
 *    column was clicked; OR put Edit / Mark fixed buttons under the table that act on the selected row.
 *    Call IssueActions.openEditDialog / markFixed / reopen and refresh() if they return true.
 *
 * refresh() runs every time this tab is opened: recompute cards, table and activity there.
 */
public class ReportedIssuesPanel extends JPanel implements Refreshable {
    private final IssueSearchBar searchBar = new IssueSearchBar();

    public ReportedIssuesPanel() {
        super(new BorderLayout());
        PageHeader header = new PageHeader("Maintenance staff", "Reported issues",
                "All reports from students and educators, ranked so the most urgent repairs come first.");
        RoundButton add = RoundButton.primary("+ Add report");
        add.addActionListener(e -> {
            if (features.issues.IssueActions.openAddDialog(this)) refresh();
        });
        header.setRight(add);
        add(header, BorderLayout.NORTH);

        JPanel body = Theme.body();
        JPanel stack = new JPanel(new GridLayout(0, 1, 0, 12));
        stack.setOpaque(false);
        stack.add(Placeholder.card("Frank", "Stat cards, issues table and Recent activity.",
                "docs/ui-reference/04-reported-issues.png"));
        stack.add(searchBar);
        body.add(stack, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        searchBar.onChange(this::refresh);
    }

    @Override
    public void refresh() {
        // TODO (Frank): recompute stat cards, table rows and recent activity
    }
}