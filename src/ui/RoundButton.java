package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Buttons from the design.
 *   RoundButton.primary("Submit report")    dark red fill
 *   RoundButton.secondary("Clear form")     white with red outline
 *   RoundButton.dark("Report an incident")  darkest maroon fill
 * setSelected(true) on a secondary button gives it the "chosen" look (role buttons, filter chips).
 */
public class RoundButton extends JButton {
    private Color fill, text, outline;
    private final Color baseFill, baseText, baseOutline;
    private int radius = 6;

    public RoundButton(String label, Color fill, Color text, Color outline) {
        super(label);
        this.fill = baseFill = fill;
        this.text = baseText = text;
        this.outline = baseOutline = outline;
        setFont(Theme.bodyBold(13));
        setForeground(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
    }

    public static RoundButton primary(String label) { return new RoundButton(label, Theme.PRIMARY, Theme.WHITE, null); }
    public static RoundButton dark(String label) { return new RoundButton(label, Theme.MAROON, Theme.WHITE, null); }
    public static RoundButton secondary(String label) { return new RoundButton(label, Theme.WHITE, Theme.MAROON, Theme.INPUT_BORDER); }

    /** Fully rounded ends, for filter chips ("All", "Critical"...). */
    public RoundButton pill() { radius = 99; return this; }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        if (selected) { fill = Theme.MAROON; text = Theme.WHITE; outline = Theme.MAROON; }
        else { fill = baseFill; text = baseText; outline = baseOutline; }
        setForeground(text);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight(), r = Math.min(radius * 2, h);
        Color f = fill;
        if (!isEnabled()) f = Theme.DIVIDER;
        else if (getModel().isPressed()) f = f.darker();
        else if (getModel().isRollover() && f != Theme.WHITE) f = f.brighter();
        else if (getModel().isRollover()) f = Theme.PINK_FAINT;
        g2.setColor(f);
        g2.fillRoundRect(0, 0, w - 1, h - 1, r, r);
        if (outline != null) {
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, w - 1, h - 1, r, r);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}