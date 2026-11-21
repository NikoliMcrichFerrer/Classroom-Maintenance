package ui;

import javax.swing.*;
import java.awt.*;

/**
 * The pink band at the top of every page, with the red diagonal shape on the left.
 *   new PageHeader("STEP 1 · STUDENT AND EDUCATOR", "Report an incident", "Describe the problem...")
 * Optional: setRight(button) for "+ Add report", setExtra(panel) for the room/date pills.
 */
public class PageHeader extends JPanel {
    private final JPanel text = new JPanel();

    public PageHeader(String eyebrow, String title, String subtitle) {
        super(new BorderLayout());
        setBackground(Theme.HEADER_BAND);
        setBorder(BorderFactory.createEmptyBorder(18, 190, 18, 44));
        setPreferredSize(new Dimension(100, 132));

        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel e = Theme.eyebrow(eyebrow);
        e.setForeground(Theme.MAROON);
        JLabel t = new JLabel(title);
        t.setFont(Theme.heading(30));
        t.setForeground(Theme.MAROON);
        text.add(e);
        text.add(Box.createVerticalStrut(4));
        text.add(t);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel s = new JLabel("<html><div style='width:420px'>" + subtitle + "</div></html>");
            s.setFont(Theme.body(13));
            s.setForeground(Theme.TEXT_MUTED);
            text.add(Box.createVerticalStrut(4));
            text.add(s);
        }
        for (Component c : text.getComponents()) ((JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
        add(text, BorderLayout.CENTER);
    }

    public void setRight(JComponent c) {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(c);
        add(wrap, BorderLayout.EAST);
    }

    public void setExtra(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        text.add(Box.createVerticalStrut(6));
        text.add(c);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.smooth(g);
        int h = getHeight();
        g2.setColor(Theme.ACCENT);
        g2.fillPolygon(new int[]{0, 155, 120, 0}, new int[]{0, 0, h, h}, 4);
        g2.setColor(Theme.WHITE);
        g2.fillPolygon(new int[]{155, 170, 135, 120}, new int[]{0, 0, h, h}, 4);
        g2.dispose();
    }
}