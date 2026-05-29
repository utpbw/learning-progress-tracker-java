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
     * Validates a credential string and returns the appropriate response message.
     * Parsing: first whitespace-separated token is the first name, last token is
     * the email, all middle tokens together form the last name.
     *
     * @param input raw credential line (already trimmed)
     * @return message to display to the user
     */
    public static String validate(String input) {
        if (input.isBlank()) {
            return "Incorrect credentials.";
        }

        String[] parts = input.trim().split("\\s+");
        if (parts.length < 3) {
            return "Incorrect credentials.";
        }

        String firstName = parts[0];
        String email = parts[parts.length - 1];

        if (!isValidName(firstName)) {
            return "Incorrect first name.";
        }

        for (int i = 1; i < parts.length - 1; i++) {
            if (!isValidName(parts[i])) {
                return "Incorrect last name.";
            }
        }

        if (!isValidEmail(email)) {
            return "Incorrect email.";
        }

        return "The student has been added.";
    }

    private static boolean isValidName(String name) {
        return NAME_PART.matcher(name).matches();
    }

    private static boolean isValidEmail(String email) {
        return EMAIL.matcher(email).matches();
    }
}
