# Job Matching Desktop Application

A Java Swing desktop application that compares a candidate profile against nine fictional job opportunities and displays the five highest-scoring recommendations. Built as a small software-development portfolio project using Java 21, SQLite, JDBC, and BCrypt.

## Features

- Seven screens: Welcome, Login, Register, Main Menu, Profile, Results, and About.
- Account registration and login with salted BCrypt password hashes (cost 12).
- One candidate profile per account, linked by user ID with an enforced foreign key.
- Profile creation, editing, persistence, and form clearing.
- Multi-select skills and languages, education and preferred-role choices, age, experience, and location inputs.
- Weighted matching, exact normalized skill comparisons, deterministic ranking, and top-five results.
- Input validation, missing-profile protection, score-dependent recommendation labels, and logout.
- Local data storage; no server, external job API, or account credentials are required.

## Technology stack

| Component | Technology |
| --- | --- |
| Language/runtime | Java 21 |
| Desktop interface | Swing, AWT, Java2D |
| Persistence | SQLite with Xerial SQLite JDBC |
| Authentication | BCrypt through `at.favre.lib:bcrypt` |
| Build | Maven 3.9+ |
| Tests | JUnit Jupiter; temporary SQLite databases |
| CI | GitHub Actions, Temurin 21 |

Dependency and plugin versions are pinned in [`pom.xml`](pom.xml). The application does not log passwords or profile data.

## Installation and running

Install JDK 21 and Maven 3.9 or later. A graphical desktop is required to run Swing; tests can run headlessly.

```sh
git clone https://github.com/SuYiNandar/java-job-matching-app.git
cd java-job-matching-app
java -version
mvn -version
mvn clean verify
mvn exec:java
```

The entry point is `com.portfolio.jobmatching.App`. Maven resolves the SQLite and BCrypt dependencies; the old manually bundled driver is not needed. The packaged JAR is not a standalone executable with dependencies: use `mvn exec:java` to launch it.

On first launch, the app creates:

```text
~/.job-matching-desktop/portfolio.db
```

Only the nine fictional jobs are seeded. There are no default users, credentials, or candidate profiles. Register a new account before signing in.

To select a different **fresh** database path:

```sh
mvn -Djobmatching.db=/absolute/path/to/portfolio.db exec:java
```

Existing portfolio databases are reused without reseeding or replacing records. An unrelated or legacy schema is rejected; there is no automatic data import or migration. Keep any original project database private. This version does not read, modify, or import it during normal startup.

### Using the application

1. Select **Get Started**, then **Register**.
2. Create an account and sign in.
3. Choose **Create Profile**, enter your details, select skills and at least two languages.
4. Select **Find Match** to save the profile and open ranked results.
5. Return to the menu to edit the saved profile, view matches, read About, or log out.

**Clear** resets the current form only. It does not delete the stored profile. **View Matches** requires a valid saved profile.

### Validation policy

- Names, usernames, and locations are trimmed, required, and length-limited.
- Email receives basic syntax validation; ownership is not verified.
- New passwords require at least eight characters, cannot be all whitespace, must match confirmation, and cannot exceed 72 UTF-8 bytes. Passwords are never trimmed.
- Age: integer 1–120. Experience: integer 0–80 years.
- Education and preferred role must be supported choices.
- At least one supported skill and two distinct supported languages are required.

The broad age range validates input, not eligibility for employment. Age and languages do not influence ranking.

## Architecture

```text
src/main/java/com/portfolio/jobmatching/
├── App.java                     # Database startup and Swing entry point
├── model/                       # User, CandidateProfile, Job, JobMatch records
├── ui/                          # The seven original Swing forms
├── database/Database.java        # Connections, schema, fictional job seed data
├── repository/                  # User, profile, and job SQL operations
├── service/                     # Authentication, validation, matching rules
└── security/PasswordHasher.java  # BCrypt hashing and verification

src/test/java/com/portfolio/jobmatching/
├── AuthenticationServiceTest.java
├── DatabaseTest.java
├── MatchingServiceTest.java
└── ValidationServiceTest.java
```

Forms handle presentation and navigation; services handle validation, authentication, and scoring; repositories execute prepared SQL; `Database` creates connections and initializes the schema. Immutable records carry data between layers. Authenticated forms receive a `User` identity rather than treating a display name as an account identifier.

The original fixed-layout styling, colors, fonts, drawing helpers, controls, and navigation have been retained. BCrypt work runs in a Swing worker so password hashing does not block the event-dispatch thread. The remaining short local database operations run synchronously.

## Database schema

| Table | Columns and constraints |
| --- | --- |
| `users` | `id` integer primary key; `fullname`; unique `username`; `email`; `password_hash` |
| `profiles` | `id` integer primary key; unique `user_id` foreign key; `name`; integer `age`; `education`; `skills`; integer `experience`; `preferred_job`; `location`; `languages` |
| `jobs` | `id` integer primary key; `title`; `company`; `required_skills`; `min_education`; `location`; `category`; integer `min_experience` |

All listed application fields are non-null. Age and experience have database range checks. Skills and languages are comma-separated tokens, deliberately keeping the schema small. `profiles.user_id` references `users.id` with `ON DELETE RESTRICT`; foreign keys are enabled on every connection. Profile saving uses an atomic upsert on `user_id`.

Schema creation and seeding run in one transaction. `PRAGMA user_version = 1` identifies this schema. Repeated startup does not drop tables, replace jobs, reset IDs, or create accounts. No legacy migration layer is included.

## Matching algorithm

The recommendation engine is deterministic and rule-based. The displayed percentage is a score out of 100, not a probability of employment or a measured accuracy metric.

| Criterion | Maximum | Rule |
| --- | ---: | --- |
| Skills | 40 | Exact matching of trimmed, case-normalized distinct skill tokens; matched required skills / required skills × 40, truncated to an integer |
| Education | 20 | Exact match, Master's/PhD, or Bachelor's against Diploma: 20; Diploma against Bachelor's: 10 |
| Preferred job | 20 | Title substring match in either direction: 20; category match or an IT job with a preference containing `Developer`: 10 |
| Location | 10 | Case-insensitive city match, or candidate location containing `any` or `remote`: 10 |
| Experience | 10 | Meets minimum: 10; one year below minimum: 5 |

The original weights and non-skill rules are preserved. JavaScript no longer satisfies a Java requirement. Scores are capped at 100, sorted descending, and tied by ascending job ID. At most five results are shown. No minimum-score filter is applied.

Labels are **Strong Match** (80+), **Good Match** (60–79), **Partial Match** (40–59), and **Limited Match** (below 40).

The nine sample roles are Software Developer, Data Analyst, UI/UX Designer, Web Developer, Project Manager, Backend Engineer, Full Stack Developer, System Analyst, and QA Engineer. Companies and vacancies are fictional demonstration data.

## Tests and CI

```sh
mvn clean verify
```

The focused suite covers scoring weights and partial credit, exact skill comparisons, integer rounding, deterministic top-five ordering, missing profiles, validation boundaries, BCrypt verification, account registration/login, SQL-injection input, profile isolation, foreign keys, duplicate usernames, repeated initialization, and refusal to alter an unrelated database.

Tests use JUnit temporary directories and synthetic data. They never open the original database or the default application database. GitHub Actions runs the same Maven verification command on Java 21 for pushes and pull requests. Desktop smoke testing is separate from headless CI.

## Screenshots

Captured from the running Java 21 application with synthetic data only.

| Screen | Screenshot |
| --- | --- |
| Welcome | [View](docs/screenshots/welcome.jpg) |
| Login | [View](docs/screenshots/login.jpg) |
| Register | [View](docs/screenshots/register.jpg) |
| Main Menu | [View](docs/screenshots/main-menu.jpg) |
| Profile | [View](docs/screenshots/profile.jpg) |
| Results | [View](docs/screenshots/results.jpg) |
| About | [View](docs/screenshots/about.jpg) |

![Ranked job recommendations](docs/screenshots/results.jpg)

## Security and privacy

- Passwords are salted BCrypt hashes; no plaintext password column or seeded account exists.
- User IDs isolate profiles even when candidates share a name.
- User input is bound through prepared statements.
- Errors shown in the GUI do not expose SQL statements or database contents.
- Local databases, SQLite sidecars, original backups, credentials, compiled classes, IDE settings, dependency JARs, and build output are ignored by Git.
- Local database contents are **not encrypted**. Protect your operating-system account and backups. BCrypt protects passwords, not other profile fields.
- Never commit real profiles, database backups, or screenshots containing personal information.

## Known limitations

- A learning/portfolio desktop prototype with nine fictional jobs; no employer portal, applications, job feed, or vacancy editor.
- No password recovery, email verification, account deletion, or persistent login.
- Age and languages are stored but do not affect scoring; language proficiency levels are not collected.
- Education, preferred-role, and flexible-location rules remain deliberately simple. `remote` expresses candidate flexibility and does not establish that a vacancy supports remote work.
- Fixed window dimensions and absolute positioning may be awkward on small displays or with font scaling. Fonts and emoji rendering vary by platform.
- SQLite handles short local operations; this is not a multi-user server application.
- No legacy data import is provided. Existing personal databases must remain private and separate.

## License

Version 1.0.0 is licensed under the [MIT License](LICENSE). Copyright (c) 2026 SuYiNandar. Third-party dependencies retain their own licenses. The repository contains no deployment or automatic publication step.
