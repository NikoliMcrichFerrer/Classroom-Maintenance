package features.checklist;

import ui.PageHeader;
import ui.Placeholder;
import ui.Refreshable;
import ui.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * OWNER: Jilian      Tab "Checklist logs" (General Maintenance only). No Figma screen; follow the
 * look of the Reported issues table (maroon header row, pills).
 *
 *  - JTable of DataStore.get().getChecklists(), newest first.
 *    Columns: DATE, ROOM, SUBMITTED BY (DataStore.get().displayName(username)), DONE ("4 of 6"),
 *             RESULT (Pill "Complete" / "Incomplete"), NOTES.
 *  - Double-click a row: dialog listing every item with ✓ / ✗, the notes, and the photo
 *    (Theme.loadImage(entry.getPhotoPath(), 400, 300)).
 *  - Small summary on top: "X checklists this week, Y% complete".
 */
public class ChecklistLogsPanel extends JPanel implements Refreshable {
    public ChecklistLogsPanel() {
        super(new BorderLayout());
        add(new PageHeader("General maintenance", "Checklist logs",
                "Every room checklist submitted by students and educators."), BorderLayout.NORTH);
        JPanel body = Theme.body();
        body.add(Placeholder.card("Jilian", "Checklist history table and detail dialog.", "(no Figma screen, match 04)"),
                BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        // TODO (Jilian)
    }
}