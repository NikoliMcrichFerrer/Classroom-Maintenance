package ui;

import data.Permissions;
import data.Session;
import features.checklist.ChecklistLogsPanel;
import features.checklist.ChecklistPanel;
import features.dashboard.RecentActivityPanel;
import features.dashboard.ReportedIssuesPanel;
import features.issues.ReportIncidentPanel;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Top bar + tab row + page area (see docs/ui-reference/02-04).
 * Team leader owns this file. Members: you should NOT need to edit it.
 * To jump to another tab from your page: MainFrame.goTo(MainFrame.TAB_REPORT);
 */
public class MainFrame extends JFrame {
    public static final String TAB_REPORT = "Report an incident";
    public static final String TAB_CHECKLIST = "Room checklist";
    public static final String TAB_ALL_REPORTS = "All reports";
    public static final String TAB_CHECKLIST_LOGS = "Checklist logs";
    public static final String TAB_ACTIVITY = "Recent activity";

    private static MainFrame current;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private final Map<String, TabLabel> tabs = new LinkedHashMap<>();

    public MainFrame() {
        super("Classroom Maintenance and Cleanliness Tracker");
        current = this;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        User u = Session.getUser();
        if (Permissions.usesReportPage(u))          pages.put(TAB_REPORT, new ReportIncidentPanel());
        if (Permissions.canSubmitChecklist(u))      pages.put(TAB_CHECKLIST, new ChecklistPanel());
        if (Permissions.canViewReportedIssues(u))   pages.put(TAB_ALL_REPORTS, new ReportedIssuesPanel());
        if (Permissions.canViewChecklistLogs(u))    pages.put(TAB_CHECKLIST_LOGS, new ChecklistLogsPanel());
        if (Permissions.canViewDashboard(u))        pages.put(TAB_ACTIVITY, new RecentActivityPanel());

        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabRow.setBackground(Theme.WHITE);
        tabRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
                BorderFactory.createEmptyBorder(0, 20, 0, 20)));
        for (Map.Entry<String, JPanel> e : pages.entrySet()) {
            content.add(e.getValue(), e.getKey());
            TabLabel t = new TabLabel(e.getKey());
            tabs.put(e.getKey(), t);
            tabRow.add(t);
        }
        content.setBackground(Theme.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.add(topBar(u), BorderLayout.NORTH);
        top.add(tabRow, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        goTo(pages.keySet().iterator().next());
    }

    /** Switch to a tab by name (use the TAB_ constants). Ignored if this role doesn't have it. */
    public static void goTo(String name) {
        if (current == null || !current.pages.containsKey(name)) return;
        JPanel p = current.pages.get(name);
        if (p instanceof Refreshable) ((Refreshable) p).refresh();
        current.cards.show(current.content, name);
        for (Map.Entry<String, TabLabel> e : current.tabs.entrySet()) e.getValue().setActive(e.getKey().equals(name));
    }

    private JPanel topBar(User u) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.MAROON_DARK);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(new Seal(44));
        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        JLabel uni = new JLabel("Batangas State University");
        uni.setFont(Theme.heading(17));
        uni.setForeground(Theme.WHITE);
        JLabel app = new JLabel("Classroom Maintenance and Cleanliness Tracker");
        app.setFont(Theme.body(12));
        app.setForeground(Theme.TEXT_ON_DARK);
        names.add(uni);
        names.add(app);
        brand.add(names);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        right.setOpaque(false);
        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH)));
        date.setFont(Theme.body(13));
        date.setForeground(Theme.TEXT_ON_DARK);
        Pill role = new Pill(u.getRole().toString(), Theme.ACCENT, Theme.WHITE, null);
        role.setToolTipText(u.getFullName());
        JLabel signOut = new JLabel("<html><u>Sign out</u></html>");
        signOut.setFont(Theme.bodyBold(13));
        signOut.setForeground(Theme.WHITE);
        signOut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signOut.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                Session.logout();
                current = null;
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        right.add(date);
        right.add(role);
        right.add(signOut);

        bar.add(brand, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** One clickable tab with the red underline when active. */
    private static class TabLabel extends JLabel {
        private boolean active;
        TabLabel(String name) {
            super(name);
            setFont(Theme.bodyBold(13));
            setForeground(Theme.MAROON);
            setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { goTo(name); }
            });
        }
        void setActive(boolean a) { active = a; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (active) {
                g.setColor(Theme.PRIMARY);
                g.fillRect(8, getHeight() - 2, getWidth() - 16, 2);
            }
        }
    }
}