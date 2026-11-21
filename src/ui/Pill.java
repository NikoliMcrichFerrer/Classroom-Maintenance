package ui;

import javax.swing.*;
import java.awt.*;

/** Small rounded tag: priority ("Critical"), status ("Open"), role ("Student"), room ("Room 304"). */
public class Pill extends JLabel {
    private final Color fill, outline;

    public Pill(String text, Color fill, Color textColor, Color outline) {
        super(text);
        this.fill = fill;
        this.outline = outline;
        setFont(Theme.bodyBold(11.5f));
        setForeground(textColor);
        setHorizontalAlignment(CENTER);
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}