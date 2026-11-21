package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Text field with the Figma look and gray placeholder text.
 *   TextInput room = new TextInput("e.g. Room 304");
 * Multi-line: TextInput.area("Describe what you see...", 4)
 */
public class TextInput extends JTextField {
    private final String placeholder;

    public TextInput(String placeholder) {
        this.placeholder = placeholder;
        Theme.styleInput(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        paintPlaceholder(this, g, placeholder);
    }

    /** A styled multi-line box with placeholder; put it in Theme.scroll(...) if text can be long. */
    public static JTextArea area(String placeholder, int rows) {
        JTextArea a = new JTextArea(rows, 20) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintPlaceholder(this, g, placeholder);
            }
        };
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return Theme.styleInput(a);
    }

    /** Password field with placeholder. */
    public static JPasswordField password(String placeholder) {
        JPasswordField p = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0) paintPlaceholder(this, g, placeholder);
            }
        };
        return Theme.styleInput(p);
    }

    static void paintPlaceholder(javax.swing.text.JTextComponent c, Graphics g, String text) {
        if (text == null || !c.getText().isEmpty()) return;
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(Theme.PLACEHOLDER);
        g2.setFont(c.getFont());
        Insets in = c.getInsets();
        g2.drawString(text, in.left, in.top + g2.getFontMetrics().getAscent());
        g2.dispose();
    }
}