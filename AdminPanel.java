package codecanon;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Admin dashboard: verify bKash/Nagad payments, view students and mentors, export CSV. */
public class AdminPanel extends JPanel {
    private final App app;

    private final JLabel sStudents = new JLabel("0");
    private final JLabel sMentors = new JLabel("0");
    private final JLabel sRegs = new JLabel("0");
    private final JLabel sPending = new JLabel("0");
    private final JLabel sRevenue = new JLabel("BDT 0");

    private List<Models.Registration> regRows = new ArrayList<>();

    private final DefaultTableModel regModel = Theme.readOnlyModel(
            "ID", "Participant", "Student email", "School / College", "Olympiad", "Mentor",
            "Fee (BDT)", "Method", "TrxID", "Status", "Registered");
    private final JTable regTable = new JTable(regModel);
    private final DefaultTableModel studentModel = Theme.readOnlyModel(
            "Name", "Email", "Phone", "School / College", "Address", "Registrations");
    private final DefaultTableModel mentorModel = Theme.readOnlyModel(
            "Name", "Email", "Phone", "Expertise", "Fee / month (BDT)", "Students");

    public AdminPanel(App app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Theme.BG);

        JButton logout = Theme.button("Log out", new Color(255, 255, 255, 60));
        logout.addActionListener(e -> app.logout());
        add(Theme.header("Admin Dashboard", "Manage registrations, payments, students and mentors", logout),
                BorderLayout.NORTH);

        // Stat cards
        JPanel stats = new JPanel(new GridLayout(1, 5, 16, 0));
        stats.setOpaque(false);
        stats.add(Theme.statCard("Students", sStudents, Theme.PRIMARY));
        stats.add(Theme.statCard("Mentors", sMentors, Theme.ACCENT));
        stats.add(Theme.statCard("Registrations", sRegs, Theme.TEXT));
        stats.add(Theme.statCard("Awaiting verification", sPending, Theme.WARNING));
        stats.add(Theme.statCard("Revenue (verified)", sRevenue, Theme.SUCCESS));

        // Registrations tab
        JButton verify = Theme.button("Verify payment", Theme.SUCCESS);
        verify.addActionListener(e -> setStatus(Models.Registration.PAID));
        JButton reject = Theme.button("Reject", Theme.DANGER);
        reject.addActionListener(e -> setStatus(Models.Registration.REJECTED));
        JButton export = Theme.button("Export CSV", Theme.PRIMARY);
        export.addActionListener(e -> exportCsv());
        JButton refresh = Theme.button("Refresh", new Color(0x475569));
        refresh.addActionListener(e -> refresh());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.add(verify);
        toolbar.add(reject);
        toolbar.add(export);
        toolbar.add(refresh);

        Theme.styleTable(regTable);
        regTable.getColumnModel().getColumn(9).setCellRenderer(Theme.statusRenderer());
        JPanel regCard = Theme.card(new BorderLayout(0, 12));
        regCard.add(toolbar, BorderLayout.NORTH);
        regCard.add(new JScrollPane(regTable), BorderLayout.CENTER);

        // Students & mentors tabs
        JTable studentTable = new JTable(studentModel);
        Theme.styleTable(studentTable);
        JTable mentorTable = new JTable(mentorModel);
        Theme.styleTable(mentorTable);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);
        tabs.addTab("Registrations & payments", regCard);
        tabs.addTab("Students", new JScrollPane(studentTable));
        tabs.addTab("Mentors", new JScrollPane(mentorTable));

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        body.add(stats, BorderLayout.NORTH);
        body.add(tabs, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    /** Reloads every table and stat from the data store. */
    public void refresh() {
        DataStore db = DataStore.get();

        regRows = new ArrayList<>(db.registrations());
        regModel.setRowCount(0);
        int pending = 0, revenue = 0;
        for (Models.Registration r : regRows) {
            regModel.addRow(new Object[]{r.id, r.participantName, r.studentEmail, r.school, r.olympiad,
                    db.mentorName(r.mentorEmail), r.fee, r.method, r.trxId, r.status, r.createdAt});
            if (r.status.equals(Models.Registration.SUBMITTED)) pending++;
            if (r.status.equals(Models.Registration.PAID)) revenue += r.fee;
        }

        studentModel.setRowCount(0);
        for (Models.Student s : db.students()) {
            studentModel.addRow(new Object[]{s.name, s.email, s.phone, s.school, s.address,
                    db.registrationsOf(s.email).size()});
        }

        mentorModel.setRowCount(0);
        for (Models.Mentor m : db.mentors()) {
            mentorModel.addRow(new Object[]{m.name, m.email, m.phone, m.expertise, m.fee,
                    db.registrationsForMentor(m.email).size()});
        }

        sStudents.setText(String.valueOf(db.students().size()));
        sMentors.setText(String.valueOf(db.mentors().size()));
        sRegs.setText(String.valueOf(regRows.size()));
        sPending.setText(String.valueOf(pending));
        sRevenue.setText("BDT " + revenue);
    }

    private void setStatus(String status) {
        int row = regTable.getSelectedRow();
        if (row < 0) {
            Theme.error(this, "Select a registration in the table first.");
            return;
        }
        Models.Registration r = regRows.get(regTable.convertRowIndexToModel(row));
        r.status = status;
        DataStore.get().save();
        refresh();
    }

    private void exportCsv() {
        File f = new File("data/registrations.csv");
        f.getParentFile().mkdirs();
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            w.print('\uFEFF'); // BOM so Excel shows Bangla text correctly
            w.println("ID,Participant,Student email,School,Olympiad,Mentor,Fee,Method,TrxID,Status,Registered");
            DataStore db = DataStore.get();
            for (Models.Registration r : regRows) {
                w.println(String.join(",",
                        csv(r.id), csv(r.participantName), csv(r.studentEmail), csv(r.school),
                        csv(r.olympiad), csv(db.mentorName(r.mentorEmail)), csv(String.valueOf(r.fee)),
                        csv(r.method), csv(r.trxId), csv(r.status), csv(r.createdAt)));
            }
            Theme.info(this, "Exported to " + f.getAbsolutePath());
        } catch (IOException ex) {
            Theme.error(this, "Export failed: " + ex.getMessage());
        }
    }

    private static String csv(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"")) + "\"";
    }
}
