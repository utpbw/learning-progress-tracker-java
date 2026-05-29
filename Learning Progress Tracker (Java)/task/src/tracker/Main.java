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
            } else {
                System.out.println("Error: unknown command!");
            }
        }
    }
}
