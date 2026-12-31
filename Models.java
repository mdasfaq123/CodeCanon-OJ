package codecanon;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Plain data classes. Serializable so DataStore can save them to disk. */
public final class Models {
    private Models() {}

    static String newId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
    }

    /** Olympiad levels and entry fees in BDT. */
    public static final Map<String, Integer> LEVELS = new LinkedHashMap<>();
    static {
        LEVELS.put("Junior (Class 6-8)", 300);
        LEVELS.put("Senior (Class 9-10)", 400);
        LEVELS.put("College / University", 500);
    }

    public static class Student implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String email, name, phone, school, address;

        public Student(String email, String name, String phone, String school, String address) {
            this.email = email;
            this.name = name;
            this.phone = phone;
            this.school = school;
            this.address = address;
        }
    }

    public static class Mentor implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String email, name, phone, expertise, bio;
        public final int fee;

        public Mentor(String email, String name, String phone, String expertise, String bio, int fee) {
            this.email = email;
            this.name = name;
            this.phone = phone;
            this.expertise = expertise;
            this.bio = bio;
            this.fee = fee;
        }
    }

    public static class Registration implements Serializable {
        private static final long serialVersionUID = 1L;

        public static final String PENDING = "Pending Payment";
        public static final String SUBMITTED = "Awaiting Verification";
        public static final String PAID = "Paid";
        public static final String REJECTED = "Rejected";

        public final String id = newId();
        public final String createdAt = now();
        public final String studentEmail, participantName, school, address, olympiad, mentorEmail;
        public final int fee;

        public String status = PENDING;
        public String method = "-", mobile = "-", trxId = "-";

        public Registration(String studentEmail, String participantName, String school, String address,
                            String olympiad, String mentorEmail, int fee) {
            this.studentEmail = studentEmail;
            this.participantName = participantName;
            this.school = school;
            this.address = address;
            this.olympiad = olympiad;
            this.mentorEmail = mentorEmail;
            this.fee = fee;
        }
    }
}
