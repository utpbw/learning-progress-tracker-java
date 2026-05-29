package tracker;

import java.util.Scanner;

/**
 * Entry point for the Learning Progress Tracker CLI application.
 * Reads commands from stdin and dispatches them until the user exits.
 */
public class Main {

    /**
     * Starts the interactive command loop, printing the app title and processing
     * commands until the user enters "exit".
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Learning Progress Tracker");

        while (true) {
            String line = scanner.nextLine();
            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                System.out.println("No input.");
            } else if (trimmed.equalsIgnoreCase("exit")) {
                System.out.println("Bye!");
                return;
            } else if (trimmed.equalsIgnoreCase("back")) {
                System.out.println("Enter 'exit' to exit the program.");
            } else if (trimmed.equalsIgnoreCase("add students")) {
                runAddStudents(scanner);
            } else {
                System.out.println("Error: unknown command!");
            }
        }
    }

    /** Enters the add-students sub-loop, validating credentials until "back" is entered. */
    private static void runAddStudents(Scanner scanner) {
        System.out.println("Enter student credentials or 'back' to return:");
        int count = 0;

        while (true) {
            String line = scanner.nextLine();
            String trimmed = line.trim();

            if (trimmed.equalsIgnoreCase("back")) {
                System.out.println("Total " + count + " students have been added.");
                return;
            }

            String result = CredentialValidator.validate(trimmed);
            System.out.println(result);
            if ("The student has been added.".equals(result)) {
                count++;
            }
        }
    }
}
