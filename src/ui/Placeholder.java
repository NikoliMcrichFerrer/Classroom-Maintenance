package ui;

import javax.swing.*;
import java.awt.*;

/** Temporary "not built yet" card. Delete its use from your panel once you start building. */
public final class Placeholder {
    private Placeholder() {}

    public static JComponent card(String owner, String what, String reference) {
        Card c = new Card();
        JLabel l = new JLabel("<html><b>TODO (" + owner + "):</b> " + what
                + "<br><br>Design: <code>" + reference + "</code><br>Instructions: the comment at the top of this class.</html>");
        l.setFont(Theme.body(14));
        l.setForeground(Theme.TEXT);
        c.add(l, BorderLayout.NORTH);
        return c;
    }
}