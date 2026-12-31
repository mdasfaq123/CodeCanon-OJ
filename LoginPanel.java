package codecanon;

import javax.swing.*;
import java.awt.*;

/** Landing screen: Gmail sign-in (students and mentors) and admin login. */
public class LoginPanel extends JPanel {
    static final String PHONE = "^01[3-9]\\d{8}$";

    private final App app;

    public LoginPanel(App app) {
        super(new BorderLayout());
        this.app = app;

        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        JLabel logo = centered(new JLabel("</>"));
        logo.setFont(new Font("Consolas", Font.BOLD, 44));
        logo.setForeground(Theme.PRIMARY);

        JLabel title = centered(new JLabel("Code Canon"));
        title.setFont(Theme.TITLE.deriveFont(30f));
        title.setForeground(Theme.TEXT);

        JLabel sub = centered(new JLabel("Programming Olympiad Registration"));
        sub.setFont(Theme.BODY);
        sub.setForeground(Theme.MUTED);

        JButton gmail = wide(Theme.button("Continue with Gmail", Theme.GOOGLE));
        gmail.addActionListener(e -> onGmail());

        JLabel hint = centered(new JLabel("<html><div style='text-align:center;width:300px'>"
                + "New here? Sign in with Gmail, then create your Student or Mentor profile."
                + "</div></html>"));
        hint.setFont(Theme.BODY);
        hint.setForeground(Theme.MUTED);

        JButton admin = wide(Theme.button("Admin dashboard login", Theme.PRIMARY));
        admin.addActionListener(e -> onAdmin());

        col.add(Box.createVerticalGlue());
        col.add(logo);
        col.add(Box.createVerticalStrut(4));
        col.add(title);
        col.add(sub);
        col.add(Box.createVerticalStrut(28));
        col.add(gmail);
        col.add(Box.createVerticalStrut(14));
        col.add(hint);
        col.add(Box.createVerticalStrut(20));
        col.add(admin);
        col.add(Box.createVerticalGlue());

        JPanel card = Theme.card(new BorderLayout());
        card.setPreferredSize(new Dimension(440, 500));
        card.add(col, BorderLayout.CENTER);

        JPanel bg = Theme.background(new GridBagLayout());
        bg.add(card);
        add(bg, BorderLayout.CENTER);
    }

    private static JLabel centered(JLabel l) {
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private static JButton wide(JButton b) {
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setPreferredSize(new Dimension(320, 46));
        b.setMaximumSize(new Dimension(320, 46));
        return b;
    }

    private void onGmail() {
        String email = GoogleAuth.signIn(this);
        if (email == null) return;

        DataStore db = DataStore.get();
        if (db.student(email) != null) { app.showStudent(email); return; }
        if (db.mentor(email) != null) { app.showMentor(email); return; }

        String[] roles = {"Student", "Mentor"};
        int choice = JOptionPane.showOptionDialog(this,
                "Welcome! Create your profile as:", "New profile",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, roles, roles[0]);
        if (choice == 0) createStudent(email);
        else if (choice == 1) createMentor(email);
    }

    private void createStudent(String email) {
        JTextField name = Theme.field(), phone = Theme.field(), school = Theme.field(), address = Theme.field();
        JPanel form = Theme.form(
                "Full name", name,
                "Mobile number (bKash / Nagad)", phone,
                "School / College", school,
                "Address", address);
        if (!Theme.confirm(this, form, "Create student profile")) return;

        String n = name.getText().trim(), p = phone.getText().trim();
        String s = school.getText().trim(), a = address.getText().trim();
        if (n.isEmpty() || s.isEmpty() || a.isEmpty() || !p.matches(PHONE)) {
            Theme.error(this, "Please fill every field. Mobile must be 11 digits, e.g. 017XXXXXXXX.");
            return;
        }
        DataStore.get().saveStudent(new Models.Student(email, n, p, s, a));
        app.showStudent(email);
    }

    private void createMentor(String email) {
        JTextField name = Theme.field(), phone = Theme.field(), expertise = Theme.field();
        JTextField fee = Theme.field(), bio = Theme.field();
        JPanel form = Theme.form(
                "Full name", name,
                "Mobile number", phone,
                "Expertise (e.g. Java, Algorithms)", expertise,
                "Monthly fee (BDT)", fee,
                "Short bio", bio);
        if (!Theme.confirm(this, form, "Create mentor profile")) return;

        String n = name.getText().trim(), p = phone.getText().trim();
        String ex = expertise.getText().trim(), b = bio.getText().trim();
        int f;
        try {
            f = Integer.parseInt(fee.getText().trim());
        } catch (NumberFormatException e) {
            f = -1;
        }
        if (n.isEmpty() || ex.isEmpty() || f < 0 || !p.matches(PHONE)) {
            Theme.error(this, "Please check the form. Fee must be a number and mobile must be 11 digits.");
            return;
        }
        DataStore.get().saveMentor(new Models.Mentor(email, n, p, ex, b.isEmpty() ? "No bio yet." : b, f));
        app.showMentor(email);
    }

    private void onAdmin() {
        JTextField user = Theme.field();
        JPasswordField pass = Theme.style(new JPasswordField(20));
        JPanel form = Theme.form("Username", user, "Password", pass);
        if (!Theme.confirm(this, form, "Admin login")) return;

        if (DataStore.ADMIN_USER.equals(user.getText().trim())
                && DataStore.ADMIN_PASS.equals(new String(pass.getPassword()))) {
            app.showAdmin();
        } else {
            Theme.error(this, "Wrong username or password.");
        }
    }
}
