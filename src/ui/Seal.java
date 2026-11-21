package ui;

import javax.swing.*;
import java.awt.*;

/**
 * The university seal. Put the exported image at assets/seal.png (export it from Figma:
 * select the "BatStateU seal" layer > Export > PNG). Until then a plain circle is drawn.
 */
public class Seal extends JComponent {
    private final int size;
    private final Image img;

    public Seal(int size) {
        this.size = size;
        ImageIcon icon = Theme.loadImage("assets/seal.png", size, size);
        this.img = icon == null ? null : icon.getImage();
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(Theme.SEAL_BG);
        g2.fillOval(0, 0, size, size);
        if (img != null) {
            g2.setClip(new java.awt.geom.Ellipse2D.Float(0, 0, size, size));
            g2.drawImage(img, 0, 0, size, size, null);
        } else {
            g2.setColor(Theme.MAROON);
            g2.setFont(Theme.heading(size / 3.6f));
            FontMetrics fm = g2.getFontMetrics();
            String t = "BSU";
            g2.drawString(t, (size - fm.stringWidth(t)) / 2, (size + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }
}