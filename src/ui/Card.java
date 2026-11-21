package ui;

import javax.swing.*;
import java.awt.*;

/**
 * White rounded card with a light border, like every box in the Figma screens.
 *   Card c = new Card();               // BorderLayout, 20px padding
 *   c.add(Theme.cardTitle("Progress"), BorderLayout.NORTH);
 * Set a different layout with c.setLayout(...) if you need one.
 */
public class Card extends JPanel {
    private Color fill = Theme.WHITE;
    private Color topStripe = null;

    public Card() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    /** Faint pink fill instead of white (e.g. "Found a problem in this room?"). */
    public Card soft() { fill = Theme.PINK_FAINT; repaint(); return this; }

    /** Dark stripe across the top edge (the stat cards on Reported issues). */
    public Card withTopStripe(Color c) { topStripe = c; repaint(); return this; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
        if (topStripe != null) {
            g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w - 1, h - 1, 16, 16));
            g2.setColor(topStripe);
            g2.fillRect(0, 0, w, 3);
            g2.setClip(null);
        }
        g2.setColor(Theme.CARD_BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
        g2.dispose();
        super.paintComponent(g);
    }
}