package codecanon;

import javax.swing.*;
import java.awt.*;

/** Main window. Switches between the login, student, mentor and admin screens. */
public class App extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final StudentPanel student = new StudentPanel(this);
    private final MentorPanel mentor = new MentorPanel(this);
    private final AdminPanel admin = new AdminPanel(this);

    public App() {
        super("Code Canon - Programming Olympiad");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        root.add(new LoginPanel(this), "login");
        root.add(student, "student");
        root.add(mentor, "mentor");
        root.add(admin, "admin");
        add(root);
    }

    public void showStudent(String email) {
        student.load(email);
        show("student");
    }

    public void showMentor(String email) {
        mentor.load(email);
        show("mentor");
    }

    public void showAdmin() {
        admin.refresh();
        show("admin");
    }

    public void logout() {
        show("login");
    }

    private void show(String name) {
        cards.show(root, name);
    }
}
