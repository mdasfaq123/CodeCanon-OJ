package codecanon;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Student dashboard: browse mentors, register for an olympiad, pay via bKash or Nagad. */
public class StudentPanel extends JPanel {
    private final App app;
    private final JPanel header;
    private final JTabbedPane tabs = new JTabbedPane();
    private final PaymentGateway gateway = new PaymentGateway.ManualMobilePayment();
    private Models.Student me;

    // ---- Mentors tab ----
    private final JTextField search = Theme.field();
    private final DefaultTableModel mentorModel = Theme.readOnlyModel("Name", "Expertise", "Fee / month (BDT)", "Phone");
    private final JTable mentorTable = new JTable(mentorModel);
    private final TableRowSorter<DefaultTableModel> mentorSorter = new TableRowSorter<>(mentorModel);
    private List<Models.Mentor> mentorRows = new ArrayList<>();

    // ---- Register tab ----
    private final JTextField participant = Theme.field(), school = Theme.field(), address = Theme.field();
    private final JComboBox<String> levelBox = Theme.style(new JComboBox<String>(Models.LEVELS.keySet().toArray(new String[0])));
    private final JComboBox<String> mentorBox = Theme.style(new JComboBox<String>());
    private final JLabel feeLabel = new JLabel();
    private List<Models.Mentor> mentorChoices = new ArrayList<>();

    // ---- Payment tab ----
    private final DefaultTableModel regModel = Theme.readOnlyModel("Participant", "School / College", "Olympiad", "Mentor", "Fee (BDT)", "Status");
    private final JTable regTable = new JTable(regModel);
    private final JComboBox<String> payBox = Theme.style(new JComboBox<String>());
    private final JComboBox<String> methodBox = Theme.style(new JComboBox<>(new String[]{"bKash", "Nagad"}));
    private final JTextField mobile = Theme.field(), trxId = Theme.field();
    private final JLabel payInfo = new JLabel();
    private List<Models.Registration> payChoices = new ArrayList<>();

    public StudentPanel(App app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Theme.BG);

        JButton logout = Theme.button("Log out", new Color(255, 255, 255, 60));
        logout.addActionListener(e -> app.logout());
        header = Theme.header("Student Dashboard", "Welcome!", logout);
        add(header, BorderLayout.NORTH);

        tabs.setFont(Theme.BOLD);
        tabs.addTab("Find Mentors", buildMentorsTab());
        tabs.addTab("Register for Olympiad", buildRegisterTab());
        tabs.addTab("Registrations & Payment", buildPaymentTab());

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        body.add(tabs, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    /** Called by App when a student signs in. */
    public void load(String email) {
        me = DataStore.get().student(email);
        Theme.setSubtitle(header, "Welcome, " + me.name + "  |  " + me.school);
        refresh();
        tabs.setSelectedIndex(0);
    }

    private JComponent buildMentorsTab() {
        JPanel card = Theme.card(new BorderLayout(0, 14));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JLabel lbl = new JLabel("Search");
        lbl.setFont(Theme.BOLD);
        JLabel hint = new JLabel("Double-click a mentor to read their bio");
        hint.setForeground(Theme.MUTED);
        top.add(lbl, BorderLayout.WEST);
        top.add(search, BorderLayout.CENTER);
        top.add(hint, BorderLayout.EAST);

        search.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String q = search.getText().trim();
                mentorSorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
            }
        });

        mentorTable.setRowSorter(mentorSorter);
        Theme.styleTable(mentorTable);
        mentorTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = mentorTable.getSelectedRow();
                if (e.getClickCount() == 2 && row >= 0) {
                    showBio(mentorRows.get(mentorTable.convertRowIndexToModel(row)));
                }
            }
        });

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(mentorTable), BorderLayout.CENTER);
        return card;
    }

    private void showBio(Models.Mentor m) {
        JTextArea area = new JTextArea(m.bio, 6, 35);
        area.setWrapStyleWord(true);
        area.setLineWrap(true);
        area.setEditable(false);
        area.setFont(Theme.BODY);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                m.name + " - " + m.expertise, JOptionPane.INFORMATION_MESSAGE);
    }

    private JComponent buildRegisterTab() {
        JPanel form = Theme.card(new BorderLayout(0, 18));
        JLabel title = new JLabel("Olympiad registration");
        title.setFont(Theme.TITLE.deriveFont(20f));
        title.setForeground(Theme.TEXT);
        form.add(title, BorderLayout.NORTH);
        form.add(Theme.form(
                "Participant name", participant,
                "School / College", school,
                "Address", address,
                "Olympiad level", levelBox,
                "Mentor (optional)", mentorBox), BorderLayout.CENTER);

        JButton submit = Theme.button("Register & continue to payment", Theme.PRIMARY);
        submit.addActionListener(e -> register());
        form.add(submit, BorderLayout.SOUTH);

        JPanel summary = Theme.card(new BorderLayout(0, 14));
        JLabel feeTitle = new JLabel("Entry fee");
        feeTitle.setFont(Theme.BOLD);
        feeTitle.setForeground(Theme.MUTED);
        feeLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        feeLabel.setForeground(Theme.SUCCESS);
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setOpaque(false);
        top.add(feeTitle);
        top.add(feeLabel);

        JLabel steps = new JLabel("<html><div style='width:280px'>"
                + "<b>How it works</b><br><br>"
                + "1. Fill in the form and register.<br>"
                + "2. Send the fee with bKash or Nagad Send Money to the merchant number.<br>"
                + "3. Enter your Transaction ID in the Payment tab.<br>"
                + "4. The admin verifies the payment and confirms your seat."
                + "</div></html>");
        steps.setFont(Theme.BODY);
        steps.setForeground(Theme.TEXT);

        summary.add(top, BorderLayout.NORTH);
        summary.add(steps, BorderLayout.CENTER);

        levelBox.addActionListener(e -> updateFee());
        updateFee();

        JPanel wrap = new JPanel(new GridLayout(1, 2, 20, 0));
        wrap.setOpaque(false);
        wrap.add(form);
        wrap.add(summary);
        return wrap;
    }

    private void updateFee() {
        Integer fee = Models.LEVELS.get((String) levelBox.getSelectedItem());
        feeLabel.setText("BDT " + (fee == null ? 0 : fee));
    }

    private void register() {
        String name = participant.getText().trim();
        String sch = school.getText().trim();
        String addr = address.getText().trim();
        if (name.isEmpty() || sch.isEmpty() || addr.isEmpty()) {
            Theme.error(this, "Please fill in participant name, school / college and address.");
            return;
        }
        String level = (String) levelBox.getSelectedItem();
        int idx = mentorBox.getSelectedIndex();
        String mentorEmail = idx > 0 ? mentorChoices.get(idx - 1).email : null;

        Models.Registration r = new Models.Registration(me.email, name, sch, addr, level, mentorEmail,
                Models.LEVELS.get(level));
        DataStore.get().addRegistration(r);

        Theme.info(this, "Registration created! Fee: BDT " + r.fee + "\nNow complete the payment in the next tab.");
        participant.setText("");
        school.setText("");
        address.setText("");
        mentorBox.setSelectedIndex(0);
        refresh();
        tabs.setSelectedIndex(2);
    }

    private JComponent buildPaymentTab() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        Theme.styleTable(regTable);
        regTable.getColumnModel().getColumn(5).setCellRenderer(Theme.statusRenderer());

        JPanel pay = Theme.card(new BorderLayout(0, 14));
        payInfo.setFont(Theme.BODY);
        payInfo.setForeground(Theme.MUTED);

        JPanel cols = new JPanel(new GridLayout(1, 2, 24, 0));
        cols.setOpaque(false);
        cols.add(Theme.form("Registration to pay", payBox, "Payment method", methodBox));
        cols.add(Theme.form("Your bKash / Nagad number", mobile, "Transaction ID (TrxID)", trxId));

        JButton submit = Theme.button("Submit payment", Theme.SUCCESS);
        submit.addActionListener(e -> submitPayment());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(payInfo, BorderLayout.CENTER);
        bottom.add(submit, BorderLayout.EAST);

        pay.add(cols, BorderLayout.CENTER);
        pay.add(bottom, BorderLayout.SOUTH);

        payBox.addActionListener(e -> updatePayInfo());
        methodBox.addActionListener(e -> updatePayInfo());

        p.add(new JScrollPane(regTable), BorderLayout.CENTER);
        p.add(pay, BorderLayout.SOUTH);
        return p;
    }

    private void updatePayInfo() {
        int i = payBox.getSelectedIndex();
        if (i < 0 || i >= payChoices.size()) {
            payInfo.setText("No registrations waiting for payment. Register for an olympiad first.");
            return;
        }
        Models.Registration r = payChoices.get(i);
        payInfo.setText("<html>Send <b>BDT " + r.fee + "</b> via " + methodBox.getSelectedItem()
                + " Send Money to <b>" + PaymentGateway.MERCHANT_NUMBER
                + "</b>, then enter your TrxID here.</html>");
    }

    private void submitPayment() {
        int i = payBox.getSelectedIndex();
        if (i < 0 || i >= payChoices.size()) {
            Theme.error(this, "Select a registration to pay for.");
            return;
        }
        try {
            gateway.submit(payChoices.get(i), (String) methodBox.getSelectedItem(),
                    mobile.getText().trim(), trxId.getText().trim());
            Theme.info(this, "Payment submitted! The admin will verify your TrxID shortly.");
            mobile.setText("");
            trxId.setText("");
            refresh();
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
        }
    }

    private void refresh() {
        DataStore db = DataStore.get();

        // Mentors
        mentorRows = new ArrayList<>(db.mentors());
        mentorModel.setRowCount(0);
        for (Models.Mentor m : mentorRows) {
            mentorModel.addRow(new Object[]{m.name, m.expertise, m.fee, m.phone});
        }

        // Mentor choices for the register form (index 0 = None)
        mentorChoices = new ArrayList<>(mentorRows);
        mentorBox.removeAllItems();
        mentorBox.addItem("None");
        for (Models.Mentor m : mentorChoices) {
            mentorBox.addItem(m.name + " (" + m.expertise + ")");
        }

        // My registrations
        List<Models.Registration> mine = db.registrationsOf(me.email);
        regModel.setRowCount(0);
        for (Models.Registration r : mine) {
            regModel.addRow(new Object[]{r.participantName, r.school, r.olympiad,
                    db.mentorName(r.mentorEmail), r.fee, r.status});
        }

        // Registrations still needing payment (set the list BEFORE filling the combo box)
        payChoices = new ArrayList<>();
        for (Models.Registration r : mine) {
            if (!r.status.equals(Models.Registration.PAID) && !r.status.equals(Models.Registration.SUBMITTED)) {
                payChoices.add(r);
            }
        }
        payBox.removeAllItems();
        for (Models.Registration r : payChoices) {
            payBox.addItem(r.olympiad + " - " + r.participantName + " (BDT " + r.fee + ")");
        }
        updatePayInfo();
    }
}
