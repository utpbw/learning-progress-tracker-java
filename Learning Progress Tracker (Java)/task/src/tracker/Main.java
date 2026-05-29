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
        StudentService service = new StudentService();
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
                runAddStudents(scanner, service);
            } else if (trimmed.equalsIgnoreCase("list")) {
                System.out.println(service.listStudents());
            } else if (trimmed.equalsIgnoreCase("add points")) {
                runAddPoints(scanner, service);
            } else if (trimmed.equalsIgnoreCase("find")) {
                runFind(scanner, service);
            } else if (trimmed.equalsIgnoreCase("statistics")) {
                runStatistics(scanner, service);
            } else if (trimmed.equalsIgnoreCase("notify")) {
                System.out.println(service.getNotifications());
            } else {
                System.out.println("Error: unknown command!");
            }
        }
    }

    /** Enters the add-students sub-loop, validating and registering until "back". */
    private static void runAddStudents(Scanner scanner, StudentService service) {
        System.out.println("Enter student credentials or 'back' to return:");
        int count = 0;

        while (true) {
            String line = scanner.nextLine();
            String trimmed = line.trim();

            if (trimmed.equalsIgnoreCase("back")) {
                System.out.println("Total " + count + " students have been added.");
                return;
            }

            String result = service.addStudent(trimmed);
            System.out.println(result);
            if ("The student has been added.".equals(result)) count++;
        }
    }

    /** Enters the add-points sub-loop, updating student scores until "back". */
    private static void runAddPoints(Scanner scanner, StudentService service) {
        System.out.println("Enter an id and points or 'back' to return:");

        while (true) {
            String line = scanner.nextLine();
            String trimmed = line.trim();

            if (trimmed.equalsIgnoreCase("back")) return;
            System.out.println(service.addPoints(trimmed));
        }
    }

    /** Enters the find sub-loop, printing student details by ID until "back". */
    private static void runFind(Scanner scanner, StudentService service) {
        System.out.println("Enter an id or 'back' to return:");

        while (true) {
            String line = scanner.nextLine();
            String trimmed = line.trim();

            if (trimmed.equalsIgnoreCase("back")) return;
            System.out.println(service.findStudent(trimmed));
        }
    }

    /**
     * Prints the statistics summary then enters a sub-loop where course names
     * show per-course details and "back" returns to the main menu.
     */
    private static void runStatistics(Scanner scanner, StudentService service) {
        System.out.println(service.getStatisticsSummary());

        while (true) {
            String line = scanner.nextLine();
            String trimmed = line.trim();

            if (trimmed.equalsIgnoreCase("back")) return;
            System.out.println(service.getCourseDetail(trimmed));
        }
    }
}
