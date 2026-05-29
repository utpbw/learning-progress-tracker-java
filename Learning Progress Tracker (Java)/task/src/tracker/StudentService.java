package tracker;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the student registry: registration, duplicate detection,
 * point updates, and lookups.
 */
public class StudentService {

    private final List<Student> students = new ArrayList<>();
    private final Map<String, Student> byId = new LinkedHashMap<>();
    private final Map<String, Student> byEmail = new LinkedHashMap<>();
    private int nextId = 10000;

    /**
     * Validates credentials, checks for duplicate email, and registers the student.
     *
     * @return "The student has been added.", "This email is already taken.", or a
     *         validation error message
     */
    public String addStudent(String credentials) {
        String error = CredentialValidator.validateFormat(credentials);
        if (error != null) {
            return error;
        }

        String[] parts = credentials.trim().split("\\s+");
        String firstName = parts[0];
        String email = parts[parts.length - 1];

        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < parts.length - 1; i++) {
            if (i > 1) sb.append(" ");
            sb.append(parts[i]);
        }
        String lastName = sb.toString();

        if (byEmail.containsKey(email.toLowerCase())) {
            return "This email is already taken.";
        }

        String id = String.valueOf(nextId++);
        Student student = new Student(id, firstName, lastName, email);
        students.add(student);
        byId.put(id, student);
        byEmail.put(email.toLowerCase(), student);
        return "The student has been added.";
    }

    /**
     * Returns the "Students:" header followed by each ID on its own line,
     * or "No students found." when the registry is empty.
     */
    public String listStudents() {
        if (students.isEmpty()) {
            return "No students found.";
        }
        StringBuilder sb = new StringBuilder("Students:");
        for (Student s : students) {
            sb.append("\n").append(s.getId());
        }
        return sb.toString();
    }

    /**
     * Parses and applies a point-update line of the form "{id} n1 n2 n3 n4".
     *
     * @return "Points updated.", "No student is found for id=….", or
     *         "Incorrect points format."
     */
    public String addPoints(String input) {
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return "Incorrect points format.";
        }

        String[] parts = trimmed.split("\\s+");
        if (parts.length != 5) {
            return "Incorrect points format.";
        }

        int[] pts = new int[4];
        for (int i = 0; i < 4; i++) {
            try {
                pts[i] = Integer.parseInt(parts[i + 1]);
                if (pts[i] < 0) return "Incorrect points format.";
            } catch (NumberFormatException e) {
                return "Incorrect points format.";
            }
        }

        Student s = byId.get(parts[0]);
        if (s == null) {
            return "No student is found for id=" + parts[0] + ".";
        }

        s.addPoints(pts[0], pts[1], pts[2], pts[3]);
        return "Points updated.";
    }

    /**
     * Looks up a student by ID and returns their accumulated points.
     *
     * @return formatted points string or "No student is found for id=…."
     */
    public String findStudent(String id) {
        String trimmed = id.trim();
        Student s = byId.get(trimmed);
        if (s == null) {
            return "No student is found for id=" + trimmed + ".";
        }
        int[] p = s.getPoints();
        return String.format("%s points: Java=%d; DSA=%d; Databases=%d; Spring=%d",
                s.getId(), p[0], p[1], p[2], p[3]);
    }

    /** Returns all registered students in insertion order. */
    public List<Student> getStudents() {
        return students;
    }
}
