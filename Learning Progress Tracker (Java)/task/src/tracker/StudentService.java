package tracker;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Manages the student registry: registration, duplicate detection,
 * point updates, lookups, and statistics.
 */
public class StudentService {

    static final String[] COURSE_NAMES = {"Java", "DSA", "Databases", "Spring"};
    static final int[] MAX_POINTS = {600, 400, 480, 550};

    private final List<Student> students = new ArrayList<>();
    private final Map<String, Student> byId = new LinkedHashMap<>();
    private final Map<String, Student> byEmail = new LinkedHashMap<>();
    private final Set<String> notifiedPairs = new LinkedHashSet<>(); // "id:courseIdx" pairs already notified
    private int nextId = 10000;

    /**
     * Validates credentials, checks for duplicate email, and registers the student.
     *
     * @return "The student has been added.", "This email is already taken.", or a
     *         validation error message
     */
    public String addStudent(String credentials) {
        String error = CredentialValidator.validateFormat(credentials);
        if (error != null) return error;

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
        if (students.isEmpty()) return "No students found.";
        StringBuilder sb = new StringBuilder("Students:");
        for (Student s : students) sb.append("\n").append(s.getId());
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
        if (trimmed.isEmpty()) return "Incorrect points format.";

        String[] parts = trimmed.split("\\s+");
        if (parts.length != 5) return "Incorrect points format.";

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
        if (s == null) return "No student is found for id=" + parts[0] + ".";

        s.addPoints(pts[0], pts[1], pts[2], pts[3]);
        return "Points updated.";
    }

    /**
     * Looks up a student by ID and returns their accumulated points in the
     * canonical format, or an error message if the ID is unknown.
     */
    public String findStudent(String id) {
        String trimmed = id.trim();
        Student s = byId.get(trimmed);
        if (s == null) return "No student is found for id=" + trimmed + ".";
        int[] p = s.getPoints();
        return String.format("%s points: Java=%d; DSA=%d; Databases=%d; Spring=%d",
                s.getId(), p[0], p[1], p[2], p[3]);
    }

    /**
     * Builds the full statistics summary: a header line followed by six category
     * lines (most/least popular, highest/lowest activity, easiest/hardest course).
     */
    public String getStatisticsSummary() {
        int[] enrolled = new int[4];
        int[] activity = new int[4];
        long[] totalPts = new long[4];

        for (Student s : students) {
            int[] subs = s.getSubmissionsPerCourse();
            int[] pts = s.getPoints();
            for (int i = 0; i < 4; i++) {
                if (subs[i] > 0) enrolled[i]++;
                activity[i] += subs[i];
                totalPts[i] += pts[i];
            }
        }

        Set<Integer> mostPop = categoryMax(enrolled);
        Set<Integer> leastPop = mostPop.isEmpty() ? Set.of() : categoryMin(enrolled, mostPop);
        Set<Integer> highAct = categoryMax(activity);
        Set<Integer> lowAct = highAct.isEmpty() ? Set.of() : categoryMin(activity, highAct);

        double[] avg = new double[4];
        for (int i = 0; i < 4; i++) {
            avg[i] = activity[i] > 0 ? (double) totalPts[i] / activity[i] : Double.NaN;
        }
        Set<Integer> easiest = categoryMaxDouble(avg);
        Set<Integer> hardest = easiest.isEmpty() ? Set.of() : categoryMinDouble(avg, easiest);

        return "Type the name of a course to see details or 'back' to quit:\n"
                + "Most popular: " + fmtCategory(mostPop) + "\n"
                + "Least popular: " + fmtCategory(leastPop) + "\n"
                + "Highest activity: " + fmtCategory(highAct) + "\n"
                + "Lowest activity: " + fmtCategory(lowAct) + "\n"
                + "Easiest course: " + fmtCategory(easiest) + "\n"
                + "Hardest course: " + fmtCategory(hardest);
    }

    /**
     * Returns the course detail block for the named course, or "Unknown course."
     * if the name is not recognised. Only enrolled students (at least one non-zero
     * submission) are listed, sorted by total points descending then ID ascending.
     */
    public String getCourseDetail(String courseName) {
        int idx = courseIndex(courseName);
        if (idx == -1) return "Unknown course.";

        List<Student> enrolled = students.stream()
                .filter(s -> s.getSubmissionsPerCourse()[idx] > 0)
                .sorted(Comparator.comparingInt((Student s) -> -s.getPoints()[idx])
                        .thenComparing(Student::getId))
                .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder(COURSE_NAMES[idx])
                .append("\nid\tpoints\tcompleted");

        for (Student s : enrolled) {
            int pts = s.getPoints()[idx];
            BigDecimal pct = BigDecimal.valueOf((long) pts * 100)
                    .divide(BigDecimal.valueOf(MAX_POINTS[idx]), 1, RoundingMode.HALF_UP);
            sb.append("\n").append(s.getId())
              .append("\t").append(pts)
              .append("\t").append(pct).append("%");
        }

        return sb.toString();
    }

    /**
     * Emits congratulation messages for every (student, course) completion that
     * has not yet been notified, then prints a total. Each trigger fires only once.
     *
     * @return the full notification block as a single string ready for printing
     */
    public String getNotifications() {
        StringBuilder sb = new StringBuilder();
        Set<String> notifiedStudents = new LinkedHashSet<>();

        for (Student s : students) {
            int[] pts = s.getPoints();
            for (int i = 0; i < 4; i++) {
                String key = s.getId() + ":" + i;
                if (pts[i] >= MAX_POINTS[i] && !notifiedPairs.contains(key)) {
                    notifiedPairs.add(key);
                    notifiedStudents.add(s.getId());
                    sb.append("To: ").append(s.getEmail()).append("\n")
                      .append("Re: Your Learning Progress\n")
                      .append("Hello, ").append(s.getFirstName()).append(" ").append(s.getLastName())
                      .append("! You have accomplished our ").append(COURSE_NAMES[i]).append(" course!\n");
                }
            }
        }

        sb.append("Total ").append(notifiedStudents.size()).append(" students have been notified.");
        return sb.toString();
    }

    /** Returns all registered students in insertion order. */
    public List<Student> getStudents() { return students; }

    // ── category helpers ────────────────────────────────────────────────────

    /** Courses with the maximum value; empty (→ "n/a") if max is zero. */
    private Set<Integer> categoryMax(int[] values) {
        int max = 0;
        for (int v : values) if (v > max) max = v;
        if (max == 0) return Set.of();
        Set<Integer> result = new LinkedHashSet<>();
        for (int i = 0; i < 4; i++) if (values[i] == max) result.add(i);
        return result;
    }

    /** Courses with the minimum value, excluding the given set; empty if nothing remains. */
    private Set<Integer> categoryMin(int[] values, Set<Integer> exclude) {
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < 4; i++) if (!exclude.contains(i) && values[i] < min) min = values[i];
        if (min == Integer.MAX_VALUE) return Set.of();
        Set<Integer> result = new LinkedHashSet<>();
        for (int i = 0; i < 4; i++) if (!exclude.contains(i) && values[i] == min) result.add(i);
        return result;
    }

    /** Courses with the highest average grade; NaN entries (no activity) are skipped. */
    private Set<Integer> categoryMaxDouble(double[] values) {
        double max = Double.NEGATIVE_INFINITY;
        for (double v : values) if (!Double.isNaN(v) && v > max) max = v;
        if (Double.isInfinite(max)) return Set.of();
        Set<Integer> result = new LinkedHashSet<>();
        for (int i = 0; i < 4; i++) if (!Double.isNaN(values[i]) && Math.abs(values[i] - max) < 1e-9) result.add(i);
        return result;
    }

    /** Courses with the lowest average grade, excluding the given set. */
    private Set<Integer> categoryMinDouble(double[] values, Set<Integer> exclude) {
        double min = Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            if (!exclude.contains(i) && !Double.isNaN(values[i]) && values[i] < min) min = values[i];
        }
        if (min == Double.MAX_VALUE) return Set.of();
        Set<Integer> result = new LinkedHashSet<>();
        for (int i = 0; i < 4; i++) {
            if (!exclude.contains(i) && !Double.isNaN(values[i]) && Math.abs(values[i] - min) < 1e-9) result.add(i);
        }
        return result;
    }

    private String fmtCategory(Set<Integer> indices) {
        if (indices.isEmpty()) return "n/a";
        return indices.stream().map(i -> COURSE_NAMES[i]).collect(Collectors.joining(", "));
    }

    /** Returns the 0-based course index for the given name (case-insensitive), or -1. */
    int courseIndex(String name) {
        String t = name.trim();
        for (int i = 0; i < COURSE_NAMES.length; i++) {
            if (COURSE_NAMES[i].equalsIgnoreCase(t)) return i;
        }
        return -1;
    }
}
