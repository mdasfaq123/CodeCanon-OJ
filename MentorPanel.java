package codecanon;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/** Mentor dashboard: shows the mentor's profile and the students who chose them. */
public class MentorPanel extends JPanel {
    private final App app;
    private final JPanel header;
    private final JLabel profile = new JLabel();
    private final JLabel statStudents = new JLabel("0");
    private final JLabel statPaid = new JLabel("0");
    private final DefaultTableModel model = Theme.readOnlyModel(
            "Participant", "School / College", "Address", "Olympiad", "Status", "Registered");
    private final JTable table = new JTable(model);
    private Models.Mentor me;

    public MentorPanel(App app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Theme.BG);

        JButton logout = Theme.button("Log out", new Color(255, 255, 255, 60));
        logout.addActionListener(e -> app.logout());
        header = Theme.header("Mentor Dashboard", "Welcome!", logout);
        add(header, BorderLayout.NORTH);

        JPanel profileCard = Theme.card(new BorderLayout());
        profile.setFont(Theme.BODY);
        profileCard.add(profile, BorderLayout.NORTH);

        JPanel top = new JPanel(new GridLayout(1, 3, 20, 0));
        top.setOpaque(false);
        top.add(profileCard);
        top.add(Theme.statCard("Assigned students", statStudents, Theme.PRIMARY));
        top.add(Theme.statCard("Paid registrations", statPaid, Theme.SUCCESS));

        Theme.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(Theme.statusRenderer());

        JPanel tableCard = Theme.card(new BorderLayout(0, 12));
        JLabel title = new JLabel("My students");
        title.setFont(Theme.BOLD);
        tableCard.add(title, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        body.add(top, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    /** Called by App when a mentor signs in. */
    public void load(String email) {
        me = DataStore.get().mentor(email);
        Theme.setSubtitle(header, "Welcome, " + me.name);
        refresh();
    }

    private void refresh() {
        profile.setText("<html><div style='width:230px'>"
                + "<b style='font-size:15px'>" + Theme.esc(me.name) + "</b><br>"
                + Theme.esc(me.expertise) + "<br>"
                + "<b>BDT " + me.fee + "</b> / month<br><br>"
                + Theme.esc(me.bio)
                + "</div></html>");

        model.setRowCount(0);
        int paid = 0;
        for (Models.Registration r : DataStore.get().registrationsForMentor(me.email)) {
            model.addRow(new Object[]{r.participantName, r.school, r.address, r.olympiad, r.status, r.createdAt});
            if (r.status.equals(Models.Registration.PAID)) paid++;
        }
        statStudents.setText(String.valueOf(model.getRowCount()));
        statPaid.setText(String.valueOf(paid));
    }
}
