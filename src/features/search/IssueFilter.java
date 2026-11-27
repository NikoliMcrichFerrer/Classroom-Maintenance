package features.search;

import model.Issue;
import model.Urgency;
import ui.RoundButton;
import ui.TextInput;
import ui.Theme;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class IssueSearchBar extends JPanel {
    private Runnable onChange = () -> { };

    private final TextInput searchBox = new TextInput("Search by room, problem or category");
    private final RoundButton priorityBtn = RoundButton.secondary("Priority order");
    private final RoundButton dateBtn = RoundButton.secondary("Report date");
    private final Map<Urgency, RoundButton> chips = new LinkedHashMap<>(); // the four urgency chips (the "All" chip is separate)
    private final RoundButton allChip = RoundButton.secondary("All").pill();
    private final JLabel countLabel = Theme.hint("Showing 0 of 0 reports");

    private Urgency urgencyFilter = null;                       // null = All
    private IssueFilter.Sort sort = IssueFilter.Sort.PRIORITY;

    public IssueSearchBar() {
        super(new BorderLayout());
        setOpaque(false);

        // ---- Row 1: search box + sort toggle ----
        JPanel sortToggle = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        sortToggle.setOpaque(false);
        sortToggle.add(priorityBtn);
        sortToggle.add(dateBtn);

        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);
        topRow.add(searchBox, BorderLayout.CENTER);
        topRow.add(sortToggle, BorderLayout.EAST);

        // ---- Row 2: "Show" chips + counts ----
        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chipRow.setOpaque(false);
        chipRow.add(Theme.label("Show"));
        chipRow.add(allChip);
        for (Urgency u : new Urgency[] { Urgency.CRITICAL, Urgency.HIGH, Urgency.MEDIUM, Urgency.LOW }) {
            RoundButton chip = RoundButton.secondary(u.toString()).pill();
            chips.put(u, chip);
            chipRow.add(chip);
        }

        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);
        bottomRow.add(chipRow, BorderLayout.WEST);
        bottomRow.add(countLabel, BorderLayout.EAST);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(topRow);
        stack.add(Box.createVerticalStrut(10));
        stack.add(bottomRow);
        add(stack, BorderLayout.CENTER);

        // ---- Behaviour ----
        searchBox.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { fireChange(); }
            @Override public void removeUpdate(DocumentEvent e) { fireChange(); }
            @Override public void changedUpdate(DocumentEvent e) { fireChange(); }
        });

        priorityBtn.addActionListener(e -> chooseSort(IssueFilter.Sort.PRIORITY));
        dateBtn.addActionListener(e -> chooseSort(IssueFilter.Sort.DATE));

        allChip.addActionListener(e -> chooseUrgency(null));
        for (Map.Entry<Urgency, RoundButton> en : chips.entrySet()) {
            Urgency u = en.getKey();
            en.getValue().addActionListener(e -> chooseUrgency(u));
        }

        // Starting state: Priority order, All
        priorityBtn.setSelected(true);
        allChip.setSelected(true);
    }

    private void chooseSort(IssueFilter.Sort s) {
        if (sort == s) return;
        sort = s;
        priorityBtn.setSelected(s == IssueFilter.Sort.PRIORITY);
        dateBtn.setSelected(s == IssueFilter.Sort.DATE);
        fireChange();
    }

    private void chooseUrgency(Urgency u) {
        if (urgencyFilter == u) return;
        urgencyFilter = u;
        allChip.setSelected(u == null);
        for (Map.Entry<Urgency, RoundButton> en : chips.entrySet()) {
            en.getValue().setSelected(en.getKey() == u);
        }
        fireChange();
    }

    public void onChange(Runnable r) { onChange = r == null ? () -> { } : r; }

    protected void fireChange() { onChange.run(); }

    public List<Issue> apply(List<Issue> issues) {
        return IssueFilter.apply(issues, getKeyword(), getUrgencyFilter(), getSort());
    }

    public void setCounts(int shown, int total) {
        countLabel.setText("Showing " + shown + " of " + total + " reports");
    }

    public String getKeyword() { return searchBox.getText().trim(); }
    public Urgency getUrgencyFilter() { return urgencyFilter; }
    public IssueFilter.Sort getSort() { return sort; }
}
