# Learning Progress Tracker

A command-line application that tracks student learning progress across four courses
on a fictional online platform. Students are registered by name and email, earn points
per course over multiple submissions, and receive congratulation notifications when they
complete a course.

## Tech Stack

| Layer       | Technology          |
|-------------|---------------------|
| Language    | Java 17+            |
| Build       | Gradle 8 (wrapper)  |
| Test runner | JUnit 4 via hs-test |
| I/O         | stdin / stdout CLI  |

## How to Run

```bash
./gradlew :Learning_Progress_Tracker__Java_-task:run --console=plain
```

The application starts on stdout and reads commands from stdin. No HTTP port is used.

## Commands

| Command        | Context       | Description                                              |
|----------------|---------------|----------------------------------------------------------|
| `exit`         | main menu     | Print `Bye!` and quit                                    |
| `back`         | main menu     | Print hint to use `exit`                                 |
| `add students` | main menu     | Enter sub-loop to register students                      |
| `list`         | main menu     | List all student IDs in registration order               |
| `add points`   | main menu     | Enter sub-loop to record course progress                 |
| `find`         | main menu     | Enter sub-loop to look up a student by ID                |
| `statistics`   | main menu     | Print category summary; enter sub-loop for course detail |
| `notify`       | main menu     | Send pending completion notifications                    |
| `back`         | any sub-loop  | Return to main menu                                      |
| `Java` / `DSA` / `Databases` / `Spring` | statistics sub-loop | Show sorted student list for that course |

## API Reference (interactive prompts)

### `add students`
```
Enter student credentials or 'back' to return:
> John Doe jdoe@mail.net
The student has been added.
> back
Total 1 students have been added.
```

### `list`
```
Students:
10000
10001
```
Prints `No students found.` when empty.

### `add points`
```
Enter an id and points or 'back' to return:
> 10000 10 5 0 3
Points updated.
```

### `find`
```
Enter an id or 'back' to return:
> 10000
10000 points: Java=10; DSA=5; Databases=0; Spring=3
```

### `statistics`
```
Type the name of a course to see details or 'back' to quit:
Most popular: Java, Spring
Least popular: DSA, Databases
Highest activity: Java
Lowest activity: Databases
Easiest course: Java
Hardest course: Spring
> Java
Java
id      points  completed
10001   420     70.0%
10000   300     50.0%
```

### `notify`
```
To: jdoe@mail.net
Re: Your Learning Progress
Hello, John Doe! You have accomplished our Java course!
Total 1 students have been notified.
```

## Validation Rules

### Student credentials: `firstName lastName email`

| Field      | Rules                                                                                    |
|------------|------------------------------------------------------------------------------------------|
| First name | ASCII letters only, hyphens `-` and apostrophes `'` allowed between letters; min 2 chars |
| Last name  | Same rules per space-separated word; multi-word last names supported                     |
| Email      | Must contain exactly one `@`; domain must include a `.`                                  |

Errors reported in order: `Incorrect credentials.` → `Incorrect first name.` → `Incorrect last name.` → `Incorrect email.`

Duplicate email: `This email is already taken.`

### Points (`add points`): `id n1 n2 n3 n4`

- Exactly four non-negative integers required.
- Wrong count or negative/non-integer value → `Incorrect points format.`
- Unknown ID → `No student is found for id=<id>.`

### Course completion thresholds

| Course    | Points to complete |
|-----------|--------------------|
| Java      | 600                |
| DSA       | 400                |
| Databases | 480                |
| Spring    | 550                |

Completion percentage = `total / threshold * 100`, rounded to one decimal place (HALF_UP).

## How to Run Tests

```bash
./gradlew :Learning_Progress_Tracker__Java_-task:test
```
