package ui;

import data.DataStore;
import data.Permissions;
import data.Session;
import model.Role;
import model.User;

import javax.swing.*;
import java.awt.*;

/** Sign-in screen (docs/ui-reference/01-sign-in.png). Team leader owns this file. */
public class LoginFrame extends JFrame {
    private enum Group {
        STUDENT("Student", "Student ID", new String[]{"View the room checklist", "Update the checklist with a photo", "Report an incident"}),
        EDUCATOR("Educator", "Employee ID", new String[]{"View the room checklist", "Update the checklist with a photo", "Report an incident"}),
        MAINTENANCE("Maintenance Staff", "Employee ID", new String[]{"See reported issues for your area", "Update repair status", "Mark issues as fixed"});

        final String label, idLabel;
        final String[] can;
        Group(String label, String idLabel, String[] can) { this.label = label; this.idLabel = idLabel; this.can = can; }
    }

    private Group group = Group.STUDENT;
    private final TextInput idField = new TextInput("Enter your ID");
    private final JPasswordField passwordField = TextInput.password("Enter your password");
    private final JLabel idLabel = Theme.label(Group.STUDENT.idLabel);
    private final JPanel canList = new JPanel();
    private final RoundButton[] roleButtons = new RoundButton[Group.values().length];

    public LoginFrame() {
        super("Classroom Maintenance and Cleanliness Tracker - Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(brandSide());
        root.add(formSide());
        setContentPane(root);
        selectGroup(Group.STUDENT);
    }

    // ---------------- Left: branding ----------------

    private JPanel brandSide() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = Theme.smooth(g);
                int w = getWidth(), h = getHeight();
                g2.setColor(Theme.WHITE);
                g2.fillPolygon(new int[]{(int) (w * 0.5), w, w, (int) (w * 0.54)}, new int[]{h, (int) (h * 0.78), (int) (h * 0.80), h}, 4);
                g2.setColor(Theme.ACCENT);
                g2.fillPolygon(new int[]{(int) (w * 0.54), w, w}, new int[]{h, (int) (h * 0.80), h}, 3);
                g2.dispose();
            }
        };
        p.setBackground(Theme.MAROON_DARK);

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        brand.setOpaque(false);
        brand.add(new Seal(80));
        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        JLabel uni = new JLabel("Batangas State University");
        uni.setFont(Theme.heading(20));
        uni.setForeground(Theme.WHITE);
        JLabel tag = new JLabel("The National Engineering University");
        tag.setFont(Theme.body(13));
        tag.setForeground(new Color(0xF7E9EA));
        names.add(uni);
        names.add(tag);
        brand.add(names);

        JLabel title = new JLabel("<html>Classroom<br>Maintenance and<br>Cleanliness Tracker</html>");
        title.setFont(Theme.heading(44));
        title.setForeground(Theme.WHITE);

        JLabel blurb = new JLabel("<html><div style='width:390px'>Report broken equipment or a messy room. The system sets the "
                + "priority automatically so the most urgent repairs are handled first.</div></html>");
        blurb.setFont(Theme.body(15));
        blurb.setForeground(Theme.TEXT_ON_DARK);

        JPanel steps = new JPanel(new GridLayout(1, 3, 10, 0));
        steps.setOpaque(false);
        steps.add(step("STEP 1", "Report", "Room, problem, description, photo and date."));
        steps.add(step("STEP 2", "Prioritize", "Low, Medium, High or Critical, set automatically."));
        steps.add(step("STEP 3", "Fix", "Maintenance staff repair and mark as fixed."));

        for (JComponent c : new JComponent[]{brand, title, blurb, steps}) c.setAlignmentX(LEFT_ALIGNMENT);
        col.add(brand);
        col.add(Box.createVerticalStrut(40));
        col.add(title);
        col.add(Box.createVerticalStrut(18));
        col.add(blurb);
        col.add(Box.createVerticalStrut(20));
        col.add(steps);
        steps.setMaximumSize(new Dimension(470, 125));

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTHWEST;
        c.weightx = 1; c.weighty = 1;
        c.insets = new Insets(50, 50, 0, 30);
        p.add(col, c);
        return p;
    }

    private JPanel step(String n, String title, String text) {
        JPanel s = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.STEP_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        s.setOpaque(false);
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 10));
        JLabel a = new JLabel(n);
        a.setFont(Theme.heading(11));
        a.setForeground(Theme.WHITE);
        JLabel b = new JLabel(title);
        b.setFont(Theme.heading(16));
        b.setForeground(Theme.WHITE);
        JLabel c = new JLabel("<html>" + text + "</html>");
        c.setFont(Theme.body(12));
        c.setForeground(Theme.TEXT_ON_DARK);
        s.add(a);
        s.add(Box.createVerticalStrut(6));
        s.add(b);
        s.add(Box.createVerticalStrut(6));
        s.add(c);
        return s;
    }

    // ---------------- Right: sign-in card ----------------

    private JPanel formSide() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(Theme.BACKGROUND);

        Card card = new Card().withTopStripe(Theme.ACCENT);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 28, 26, 28));

        JLabel title = new JLabel("Sign in");
        title.setFont(Theme.heading(28));
        title.setForeground(Theme.MAROON);
        JLabel sub = Theme.hint("Choose your role and enter your account.");
        sub.setFont(Theme.body(14));

        JPanel roles = new JPanel();
        roles.setLayout(new BoxLayout(roles, BoxLayout.X_AXIS));
        roles.setOpaque(false);
        for (Group g : Group.values()) {
            RoundButton b = RoundButton.secondary(g.label);
            b.setFont(Theme.bodyBold(14));
            b.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
            b.addActionListener(e -> selectGroup(g));
            roleButtons[g.ordinal()] = b;
            roles.add(b);
            roles.add(Box.createHorizontalStrut(8));
        }

        RoundButton show = RoundButton.secondary("Show");
        show.addActionListener(e -> {
            boolean hidden = passwordField.getEchoChar() != 0;
            passwordField.setEchoChar(hidden ? (char) 0 : '•');
            show.setText(hidden ? "Hide" : "Show");
        });
        passwordField.setEchoChar('•');
        JPanel pwRow = new JPanel(new BorderLayout(8, 0));
        pwRow.setOpaque(false);
        pwRow.add(passwordField, BorderLayout.CENTER);
        pwRow.add(show, BorderLayout.EAST);

        RoundButton signIn = RoundButton.primary("Sign in");
        signIn.setFont(Theme.bodyBold(15));
        signIn.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        signIn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(signIn);
        JPanel signInRow = new JPanel(new BorderLayout());
        signInRow.setOpaque(false);
        signInRow.add(signIn);

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.DIVIDER);
        canList.setOpaque(false);
        canList.setLayout(new BoxLayout(canList, BoxLayout.Y_AXIS));

        JComponent[] rows = {title, gap(6), sub, gap(22), Theme.label("Role"), gap(8), roles, gap(20), idLabel, gap(8),
                idField, gap(18), Theme.label("Password"), gap(8), pwRow, gap(24), signInRow, gap(20), sep, gap(16),
                Theme.eyebrow("This role can"), gap(10), canList};
        for (JComponent c : rows) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            if (c instanceof JTextField || c == pwRow || c == signInRow || c == sep) {
                c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
            }
            card.add(c);
        }
        card.setPreferredSize(new Dimension(440, card.getPreferredSize().height + 50));

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        card.setAlignmentX(CENTER_ALIGNMENT);
        col.add(card);
        col.add(Box.createVerticalStrut(18));
        JLabel version = Theme.hint("Document version 1.0");
        version.setAlignmentX(CENTER_ALIGNMENT);
        col.add(version);
        side.add(col);
        return side;
    }

    private static JComponent gap(int h) { return (JComponent) Box.createVerticalStrut(h); }

    private void selectGroup(Group g) {
        group = g;
        for (Group x : Group.values()) roleButtons[x.ordinal()].setSelected(x == g);
        idLabel.setText(g.idLabel);
        canList.removeAll();
        for (String line : g.can) {
            JLabel l = new JLabel("✓  " + line);
            l.setFont(Theme.body(14));
            l.setForeground(Theme.MAROON);
            l.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
            canList.add(l);
        }
        canList.revalidate();
        canList.repaint();
    }

    private void attemptLogin() {
        User u = DataStore.get().login(idField.getText().trim(), new String(passwordField.getPassword()));
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Wrong ID or password.", "Sign in failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean matches = (group == Group.MAINTENANCE) == Permissions.isMaintenance(u)
                && (group != Group.STUDENT || u.getRole() == Role.STUDENT)
                && (group != Group.EDUCATOR || u.getRole() == Role.EDUCATOR);
        if (!matches) {
            JOptionPane.showMessageDialog(this, "This account is not a " + group.label + " account.\n"
                    + "Pick the right role above.", "Sign in failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Session.login(u);
        new MainFrame().setVisible(true);
        dispose();
    }
}