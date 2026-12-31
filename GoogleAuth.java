package codecanon;

import javax.swing.*;
import java.awt.*;
import java.util.regex.Pattern;

/**
 * Gmail sign-in.
 *
 * DEMO MODE: asks the user to type their Gmail address.
 * PRODUCTION: replace signIn() with Google OAuth 2.0 (Google Sign-In for Java / Google API Client),
 * which opens the Google login page in the browser and returns a verified email. See README.
 */
public final class GoogleAuth {
    private GoogleAuth() {}

    private static final Pattern GMAIL = Pattern.compile("^[\\w.+-]+@gmail\\.com$", Pattern.CASE_INSENSITIVE);

    /** Returns the verified Gmail address, or null if the user cancelled. */
    public static String signIn(Component parent) {
        String email = JOptionPane.showInputDialog(parent,
                "Enter your Gmail address to continue with Google:",
                "Sign in with Google", JOptionPane.QUESTION_MESSAGE);
        if (email == null) return null;
        email = email.trim().toLowerCase();
        if (!GMAIL.matcher(email).matches()) {
            JOptionPane.showMessageDialog(parent, "Please enter a valid @gmail.com address.",
                    "Invalid address", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return email;
    }
}
