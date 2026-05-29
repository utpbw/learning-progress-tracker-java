package tracker;

/** Holds a student's identity, accumulated course points, and submission counts. */
public class Student {

    private final String id;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final int[] points = new int[4];             // Java, DSA, Databases, Spring
    private final int[] submissionsPerCourse = new int[4]; // non-zero submission count per course

    /** Creates a student with the given identity; all totals start at zero. */
    public Student(String id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public int[] getPoints() { return points; }
    public int[] getSubmissionsPerCourse() { return submissionsPerCourse; }

    /**
     * Adds the given point increments to each course total and tracks non-zero
     * submissions so that enrollment and activity statistics can be computed.
     */
    public void addPoints(int java, int dsa, int databases, int spring) {
        int[] incoming = {java, dsa, databases, spring};
        for (int i = 0; i < 4; i++) {
            points[i] += incoming[i];
            if (incoming[i] > 0) submissionsPerCourse[i]++;
        }
    }
}
