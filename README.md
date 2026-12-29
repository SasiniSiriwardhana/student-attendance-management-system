# Student Attendance Management System (SAMS)

A Java 17 desktop application built with JavaFX, Hibernate ORM, and MySQL for managing courses, students, lecturers, class schedules, and daily student attendance with role-based dashboards.

## Key Features

- **Role-Based Access Control:** Separate dashboards for **Admin** and **Lecturer** accounts.
- **Secure Authentication:** BCrypt password hashing with automatic migration of legacy plain-text sample accounts on successful login, constant-time fallback comparison, and safe session cleanup.
- **Admin Management:** CRUD workflows for Courses, Students, Lecturers, and Class Schedules with centralized validation, delete confirmations, and inline user feedback.
- **Lecturer Workflows:** View assigned classes (`My Classes`), mark attendance with duplicate prevention and a **Mark All Present** shortcut, and generate filtered reports.
- **Attendance Reporting & Export:** Filter by student, course, and date range; inspect Present/Late/Excused/Absent counts and 80% attendance threshold warnings; export to CSV with formula-injection neutralization.
- **Clean Layered Architecture:** Presentation (JavaFX FXML/Controllers) → Service (with constructor dependency injection) → DAO (Hibernate ORM with batched duplicate-free writes).

## Technologies Used

- **Java 17**
- **JavaFX 17** (FXML, CSS, Controls)
- **Hibernate ORM 6.4** & **Jakarta Persistence**
- **MySQL 8.0**
- **jBCrypt 0.4** for password hashing
- **JUnit 5** for unit testing
- **Maven** for build and dependency management
- **Docker Compose** (optional local MySQL setup)
- **GitHub Actions** for automated build and test CI

## Architecture Overview

```text
src/main/java/com/sams/
├── Main.java                  # JavaFX entry point and Hibernate shutdown hook
├── controller/                # FXML controllers and UI interaction logic
├── service/ & service/impl/   # Business logic with constructor DI
├── dao/ & dao/impl/           # Hibernate data access and batch queries
├── entity/                    # JPA/Hibernate domain entities
└── util/                      # Hibernate, BCrypt, CSV, validation, session, and UI helpers

src/main/resources/
├── hibernate.cfg.xml          # Base Hibernate configuration
├── css/styles.css             # Shared desktop theme and focus styling
└── view/                      # FXML screens for login, admin, and lecturer workflows
```

## Getting Started

### Option 1: Local MySQL via Docker Compose (Recommended)

1. Start MySQL (automatically initializes `sams_db` and sample data from `sams_schema.sql`):
   ```bash
   docker compose up -d
   ```
2. Set the database environment variables (see `.env.example`):
   ```bash
   # PowerShell
   $env:SAMS_DB_URL="jdbc:mysql://localhost:3306/sams_db?useSSL=false&serverTimezone=UTC"
   $env:SAMS_DB_USER="root"
   $env:SAMS_DB_PASSWORD="sams_dev_password"
   ```
3. Run the application:
   ```bash
   mvn javafx:run
   ```

### Option 2: Manual MySQL Setup

1. Open MySQL Workbench or CLI and execute `sams_schema.sql` from the repository root.
2. Either set the `SAMS_DB_URL`, `SAMS_DB_USER`, and `SAMS_DB_PASSWORD` environment variables or update `src/main/resources/hibernate.cfg.xml` with your local MySQL credentials.
3. Build and launch:
   ```bash
   mvn javafx:run
   ```
   Or open the project as a Maven project in IntelliJ IDEA / Eclipse and run `com.sams.Main`.

## Sample Login Credentials

| Role | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` |
| **Lecturer** | `lecturer_rathnayake` | `pass123` |
| **Lecturer** | `lecturer_peiris` | `pass123` |
| **Lecturer** | `lecturer_wijesinghe` | `pass123` |

## Testing & CI

Run the JUnit 5 unit test suite with Maven:

```bash
mvn test
```

GitHub Actions (`.github/workflows/ci.yml`) runs `mvn -B test` on every push and pull request to `main` using JDK 17 (Temurin).

## Screenshots

![Login Screen](screenshots/1.png)
![Admin Dashboard](screenshots/2.png)
![Student Management](screenshots/3.png)
