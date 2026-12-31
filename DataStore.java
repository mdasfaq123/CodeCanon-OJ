package codecanon;

import java.io.*;
import java.util.*;

/**
 * Stores all app data in data/codecanon.dat.
 * For a production deployment, replace the persistence with MySQL/PostgreSQL via JDBC.
 */
public final class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "admin123"; // CHANGE before real use

    private static final File FILE = new File("data/codecanon.dat");
    private static DataStore instance;

    private final Map<String, Models.Student> students = new LinkedHashMap<>();
    private final Map<String, Models.Mentor> mentors = new LinkedHashMap<>();
    private final List<Models.Registration> registrations = new ArrayList<>();

    private DataStore() {}

    public static synchronized DataStore get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static DataStore load() {
        if (FILE.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE))) {
                return (DataStore) in.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Could not read saved data, starting fresh: " + e.getMessage());
            }
        }
        return new DataStore();
    }

    public synchronized void save() {
        try {
            FILE.getParentFile().mkdirs();
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
                out.writeObject(this);
            }
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    // ---- students ----
    public Models.Student student(String email) { return students.get(email); }
    public Collection<Models.Student> students() { return students.values(); }
    public void saveStudent(Models.Student s) { students.put(s.email, s); save(); }

    // ---- mentors ----
    public Models.Mentor mentor(String email) { return mentors.get(email); }
    public Collection<Models.Mentor> mentors() { return mentors.values(); }
    public void saveMentor(Models.Mentor m) { mentors.put(m.email, m); save(); }

    public String mentorName(String email) {
        if (email == null) return "None";
        Models.Mentor m = mentors.get(email);
        return m == null ? email : m.name;
    }

    // ---- registrations ----
    public List<Models.Registration> registrations() { return registrations; }

    public void addRegistration(Models.Registration r) { registrations.add(r); save(); }

    public List<Models.Registration> registrationsOf(String studentEmail) {
        List<Models.Registration> out = new ArrayList<>();
        for (Models.Registration r : registrations) {
            if (r.studentEmail.equals(studentEmail)) out.add(r);
        }
        return out;
    }

    public List<Models.Registration> registrationsForMentor(String mentorEmail) {
        List<Models.Registration> out = new ArrayList<>();
        for (Models.Registration r : registrations) {
            if (mentorEmail.equals(r.mentorEmail)) out.add(r);
        }
        return out;
    }
}
