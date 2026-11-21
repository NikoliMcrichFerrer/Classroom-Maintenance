package features.checklist;

import ui.PageHeader;
import ui.Placeholder;
import ui.Refreshable;
import ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * OWNER: Jilian (CHECKLIST)      DESIGN: docs/ui-reference/03-room-checklist.png
 * Shown to Students and Educators.
 *
 * LAYOUT
 *  - Header: done, but the design shows a room pill + date pill under the title. Replace the
 *    room pill with a room picker (JComboBox or TextInput) since rooms aren't assigned yet;
 *    use header.setExtra(yourPanel).
 *  - Left Card "Today's checklist": one row per DataStore.get().getChecklistItems().
 *    Each row is a bordered box with a JCheckBox; ticked items show strikethrough text
 *    (setText("<html><strike>" + item + "</strike></html>")).
 *    Below: "Notes (optional)" TextInput.area("Anything the next group should know", 3).
 *  - Right column:
 *      Card "Progress": big number done (Theme.heading(36)), "of N tasks done", a progress bar
 *      (paint it, or JProgressBar with setForeground(Theme.PRIMARY)).
 *      Card "Photo proof": file chooser like Gian's; DataStore.get().importPhoto(file).
 *         RoundButton.primary("Submit checklist") at the bottom.
 *      Card(soft) "Found a problem in this room?": RoundButton.dark("Report an incident")
 *         -> MainFrame.goTo(MainFrame.TAB_REPORT).
 *
 * SUBMIT
 *  - Room required. If not every task is ticked, ask with JOptionPane.showConfirmDialog whether
 *    to submit anyway. (Photo: design says required; decide with the team. Optional is friendlier.)
 *  - Build a LinkedHashMap<String,Boolean> item -> ticked, then
 *    DataStore.get().addChecklist(new ChecklistEntry(room, results, notes, photoPath,
 *        Session.getUser().getUsername(), LocalDateTime.now()));
 *  - Success message, clear the ticks.
 *
 * OPTIONAL: the design's "Edit" / "+ Add item" buttons -> DataStore.get().setChecklistItems(list).
 * Recommend letting only Educators do this (Session.getUser().getRole() == Role.EDUCATOR); ask the leader.
 */
public class ChecklistPanel extends JPanel implements Refreshable {
    public ChecklistPanel() {
        super(new BorderLayout());
        add(new PageHeader("Assigned cleanliness check", "Room checklist", null), BorderLayout.NORTH);
        JPanel body = Theme.body();
        body.add(Placeholder.card("Jilian", "Today's checklist, Progress, Photo proof and the Report shortcut.",
                "docs/ui-reference/03-room-checklist.png"), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        // TODO (Jilian): reload the checklist items in case they changed
    }
}