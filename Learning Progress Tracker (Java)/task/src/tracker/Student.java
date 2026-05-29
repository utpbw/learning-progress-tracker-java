package tracker;

/** Holds a student's identity and accumulated course points. */
public class Student {

    private final String id;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final int[] points = new int[4]; // Java, DSA, Databases, Spring

    /** Creates a student with the given identity; all point totals start at zero. */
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

    /** Adds the given increments to each course's running total. */
    public void addPoints(int java, int dsa, int databases, int spring) {
        points[0] += java;
        points[1] += dsa;
        points[2] += databases;
        points[3] += spring;
    }
}
