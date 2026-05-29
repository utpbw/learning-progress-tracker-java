# Architecture

## Stage 1 — No empty lines here

**Goal:** Basic interactive REPL: print title, handle `exit`, blank input, and unknown commands.

**Files added:**
```
task/src/tracker/
└── Main.java
```

**API (before → after):**

| Input   | Response                    |
|---------|-----------------------------|
| (start) | `Learning Progress Tracker` |
| (blank) | `No input.`                 |
| `exit`  | `Bye!`                      |
| other   | `Error: unknown command!`   |

---

## Stage 2 — Verify new users

**Goal:** Register students with validated credentials; count additions per session.

**Files added:**
```
task/src/tracker/
└── CredentialValidator.java
```
**Files modified:** `Main.java`

**New commands:**

| Input             | Response                                                  |
|-------------------|-----------------------------------------------------------|
| `back` (main)     | `Enter 'exit' to exit the program.`                       |
| `add students`    | Enters sub-loop; prints prompt                            |
| (credentials)     | `The student has been added.` / validation error message  |
| `back` (sub-loop) | `Total N students have been added.`                       |

**Validation regex (name part):** `^[A-Za-z]([A-Za-z]|[-'][A-Za-z])+$` — starts/ends with letter, hyphens/apostrophes only between letters, never adjacent, min 2 chars.

**Email:** exactly one `@`, a `.` somewhere after `@`.

**Note:** `CredentialValidator.validateFormat()` returns `null` on success (not a message string) so the service layer can own the success response.

---

## Stage 3 — A detailed record

**Goal:** Persist students with unique IDs, detect duplicate email, track per-course points, add `list`/`add points`/`find` commands.

**Files added:**
```
task/src/tracker/
├── Student.java
└── StudentService.java
```
**Files modified:** `Main.java`, `CredentialValidator.java`

**New commands:**

| Input         | Response / behaviour                                         |
|---------------|--------------------------------------------------------------|
| `list`        | `Students:\n10000\n10001…` or `No students found.`           |
| `add points`  | Sub-loop: `{id} n1 n2 n3 n4` → `Points updated.` or error   |
| `find`        | Sub-loop: `{id}` → `{id} points: Java=…; DSA=…; …`          |

**Points format errors:** wrong token count, negative number, non-integer.

**IDs:** sequential integers starting at 10000 (stored as `String`).

**Note:** `StudentService.addStudent()` calls `CredentialValidator.validateFormat()` internally, so `Main` only ever calls `service.addStudent(line)`.

---

## Stage 4 — Retrieving statistics

**Goal:** Add `statistics` command with six computed categories and per-course sorted detail.

**Files modified:** `Student.java`, `StudentService.java`, `Main.java`

**Student** gained `int[] submissionsPerCourse`: incremented per course whenever a non-zero point value is submitted. This enables enrollment count (at least one non-zero submission) and activity count (total non-zero submissions).

**New command:**

| Input                    | Response                                              |
|--------------------------|-------------------------------------------------------|
| `statistics`             | Prints 7-line summary, enters course-name sub-loop    |
| `Java`/`DSA`/…           | Course name + `id\tpoints\tcompleted` header + rows   |
| unknown (in stats loop)  | `Unknown course.`                                     |

**Category logic:**
- Most/Least popular → by enrollment count; "least" excludes courses already in "most"
- Highest/Lowest activity → by non-zero submission count; same exclusion rule
- Easiest/Hardest → by average points per submission; same exclusion rule
- Any category whose "opposite" captured all courses → `n/a`
- All categories are `n/a` when there are no submissions at all

**Percentage:** `BigDecimal.valueOf(pts * 100L).divide(BigDecimal.valueOf(max), 1, RoundingMode.HALF_UP)`

**Bug fixed during development:** When no students exist, `categoryMax` returns empty correctly, but `categoryMin` with an empty exclusion set would find min=0 across all courses and return all four. Fixed by skipping `categoryMin` when `categoryMax` is empty.

---

## Stage 5 — Notification service

**Goal:** Add `notify` command that sends one-time congratulation messages for course completions.

**Files modified:** `StudentService.java`, `Main.java`

**New command:**

| Input    | Response                                               |
|----------|--------------------------------------------------------|
| `notify` | Zero or more 3-line notification blocks + total line   |

**Notification block:**
```
To: {email}
Re: Your Learning Progress
Hello, {firstName} {lastName}! You have accomplished our {courseName} course!
```

**Deduplication:** `Set<String> notifiedPairs` stores `"studentId:courseIndex"` keys; a pair is only notified once regardless of how many times `notify` is called. Total = distinct students with at least one new notification.

**Note:** Method named `getNotifications()` instead of `notify()` because `Object.notify()` is `final` and cannot be overridden.

---

## Final Package Map

```
task/src/tracker/
├── Main.java               — command dispatcher and sub-loop methods
├── CredentialValidator.java — name/email format validation (returns null on success)
├── Student.java            — data: id, name, email, points[4], submissionsPerCourse[4]
└── StudentService.java     — registry, business logic, statistics, notifications
```

---

## Recurring Fixes

| Issue | Root cause | Fix |
|-------|-----------|-----|
| `stagerepositories` breaks Gradle | Hyperskill IDE plugin replaced `repositories` with an unknown keyword | Removed the invalid block; root `build.gradle` already provides all necessary repos |
| "Least popular: Java, DSA, Databases, Spring" when no students | `categoryMin` scanned all-zero values and returned all four courses | Skip `categoryMin` (and equivalent) when the "max" category is empty |
| Compile error on `notify()` method | `Object.notify()` is `final`; subclass cannot override it | Renamed to `getNotifications()` |
