package ui;

import model.IssueStatus;
import model.Urgency;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Colors, fonts and small helpers taken from the Figma file (docs/ui-reference/).
 * Use these instead of typing hex codes or fonts in your own panel.
 */
public final class Theme {
    private Theme() {}

    // ---- Colors (exact values from Figma) ----
    public static final Color MAROON_DARK = new Color(0x68121A);   // top bar, sign-in left side
    public static final Color MAROON = new Color(0x6A1219);        // headings, main text, selected chip
    public static final Color PRIMARY = new Color(0x8E1A22);       // primary buttons, accents
    public static final Color ACCENT = new Color(0xA11D27);        // red stripes, role pill
    public static final Color STEP_CARD = new Color(0x7A1820);
    public static final Color TEXT = MAROON;
    public static final Color TEXT_MUTED = new Color(0x7A2A30);
    public static final Color PLACEHOLDER = new Color(0x8A5A5E);
    public static final Color TEXT_ON_DARK = new Color(0xF2D6D8);
    public static final Color INPUT_BORDER = new Color(0xB5626A);
    public static final Color CARD_BORDER = new Color(0xF0DCDE);
    public static final Color DIVIDER = new Color(0xEAD3D5);
    public static final Color BACKGROUND = new Color(0xFCF3F3);
    public static final Color HEADER_BAND = new Color(0xF8E1E3);
    public static final Color PINK_SOFT = new Color(0xF6DADD);
    public static final Color PINK_FAINT = new Color(0xFBEDEE);
    public static final Color SEAL_BG = new Color(0xF3E3C3);
    public static final Color WHITE = Color.WHITE;

    // ---- Fonts ----
    // Figma uses Montserrat (headings) and Inter (body). If the .ttf files are in assets/fonts/
    // they are loaded; otherwise Java's SansSerif is used, which looks fine.
    private static final Font HEADING_BASE = loadFont("assets/fonts/Montserrat-ExtraBold.ttf", new Font("SansSerif", Font.BOLD, 12));
    private static final Font BODY_BASE = loadFont("assets/fonts/Inter-Regular.ttf", new Font("SansSerif", Font.PLAIN, 12));
    private static final Font BODY_BOLD_BASE = loadFont("assets/fonts/Inter-SemiBold.ttf", new Font("SansSerif", Font.BOLD, 12));

    /** Montserrat ExtraBold. Page titles: 30, card titles: 17, brand name: 17. */
    public static Font heading(float size) { return HEADING_BASE.deriveFont(size); }
    /** Inter Regular. Normal text: 13-14. */
    public static Font body(float size) { return BODY_BASE.deriveFont(size); }
    /** Inter SemiBold. Labels, buttons, table text: 12-14. */
    public static Font bodyBold(float size) { return BODY_BOLD_BASE.deriveFont(size); }

    private static Font loadFont(String path, Font fallback) {
        try {
            File f = new File(path);
            if (!f.exists()) return fallback;
            Font font = Font.createFont(Font.TRUETYPE_FONT, f);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (Exception e) {
            return fallback;
        }
    }

    // ---- Quick builders ----

    /** Standard label, e.g. form field labels ("Room number"). */
    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(bodyBold(12));
        l.setForeground(TEXT);
        return l;
    }

    /** Small grey helper text under a title ("Tick each task when it is done."). */
    public static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(body(12));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    /** Card title ("Incident details", "Progress"). */
    public static JLabel cardTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(heading(16));
        l.setForeground(TEXT);
        return l;
    }

    /** Uppercase small label ("OPEN", "THIS ROLE CAN"). */
    public static JLabel eyebrow(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(heading(10.5f));
        l.setForeground(PRIMARY);
        return l;
    }

    /** Gives a JTextField / JTextArea / JPasswordField the Figma input look. */
    public static <T extends JTextComponent> T styleInput(T field) {
        field.setFont(body(14));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(INPUT_BORDER, 6), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        return field;
    }

    /** Wrap a JTable/JTextArea in a scroll pane without the default grey border. */
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(WHITE);
        return sp;
    }

    /** The white page body under the PageHeader, with the standard padding. */
    public static JPanel body() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(BACKGROUND);
        p.setBorder(BorderFactory.createEmptyBorder(16, 44, 20, 44));
        return p;
    }

    /** Loads an image from a path, scaled to fit inside maxW x maxH. Returns null if missing. */
    public static ImageIcon loadImage(String path, int maxW, int maxH) {
        if (path == null || path.isEmpty()) return null;
        Path p = Paths.get(path);
        if (!Files.exists(p)) return null;
        ImageIcon icon = new ImageIcon(p.toString());
        int w = icon.getIconWidth(), h = icon.getIconHeight();
        if (w <= 0 || h <= 0) return null;
        double s = Math.min(1.0, Math.min((double) maxW / w, (double) maxH / h));
        return new ImageIcon(icon.getImage().getScaledInstance((int) (w * s), (int) (h * s), Image.SCALE_SMOOTH));
    }

    // ---- Pills for priority and status (use these in tables too) ----

    public static Pill urgencyPill(Urgency u) {
        switch (u) {
            case CRITICAL: return new Pill(u.toString(), PRIMARY, WHITE, null);
            case HIGH:     return new Pill(u.toString(), PINK_SOFT, PRIMARY, null);
            case MEDIUM:   return new Pill(u.toString(), new Color(0xF8E6E8), MAROON, null);
            default:       return new Pill(u.toString(), PINK_FAINT, TEXT_MUTED, null);
        }
    }

    public static Pill statusPill(IssueStatus s) {
        switch (s) {
            case FIXED:       return new Pill(s.toString(), MAROON, WHITE, null);
            case IN_PROGRESS: return new Pill(s.toString(), PINK_SOFT, MAROON, null);
            default:          return new Pill(s.toString(), WHITE, MAROON, MAROON);
        }
    }

    /** Anti-aliasing on, for custom painting. */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** A 1px rounded outline border. */
    public static class RoundBorder implements Border {
        private final Color color;
        private final int radius;
        public RoundBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius * 2, radius * 2);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
        @Override public boolean isBorderOpaque() { return false; }
    }
}