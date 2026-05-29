package tracker;

import java.util.regex.Pattern;

/**
 * Validates student credentials (first name, last name, email) against
 * the platform's registration rules.
 */
public class CredentialValidator {

    /**
     * Matches a single name part: starts/ends with a letter, may contain hyphens
     * or apostrophes between letters (never adjacent), minimum two characters.
     */
    private static final Pattern NAME_PART = Pattern.compile(
            "^[A-Za-z]([A-Za-z]|[-'][A-Za-z])+$"
    );

    /** Matches a syntactically valid email: name@domain.tld with exactly one '@'. */
    private static final Pattern EMAIL = Pattern.compile(
            "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"
    );

    /**
     * Checks credential format and returns an error message, or {@code null} if valid.
     * Parsing: first whitespace-separated token is the first name, last token is
     * the email, all middle tokens together form the last name.
     */
    public static String validateFormat(String input) {
        if (input == null || input.isBlank()) {
            return "Incorrect credentials.";
        }

        String[] parts = input.trim().split("\\s+");
        if (parts.length < 3) {
            return "Incorrect credentials.";
        }

        if (!isValidName(parts[0])) {
            return "Incorrect first name.";
        }

        for (int i = 1; i < parts.length - 1; i++) {
            if (!isValidName(parts[i])) {
                return "Incorrect last name.";
            }
        }

        if (!isValidEmail(parts[parts.length - 1])) {
            return "Incorrect email.";
        }

        return null;
    }

    private static boolean isValidName(String name) {
        return NAME_PART.matcher(name).matches();
    }

    private static boolean isValidEmail(String email) {
        return EMAIL.matcher(email).matches();
    }
}
