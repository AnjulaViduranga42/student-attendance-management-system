# Student Attendance Management System (SAMS)

Student Name - A. V. Anjula Viduranga
NIC - 200202800480

SAMS is a Java desktop application developed for the Object-Oriented Programming coursework. The system helps an educational institution manage courses, subjects, students, lecturers, class schedules, attendance marking, and attendance reports.

The application follows a layered architecture:

- Presentation Layer: JavaFX screens and controllers
- Service Layer: business rules and validation
- Data Access Layer: DAO classes with JDBC queries
- Data Layer: MySQL database

## Technologies Used

- Java 17
- JavaFX 21
- JDBC
- MySQL
- Maven
- Git and GitHub

## Main Features

- User login with role-based access control
- Admin dashboard with full system access
- Lecturer dashboard with restricted access
- Course CRUD operations
- Subject CRUD operations linked to courses
- Student CRUD operations linked to courses
- Lecturer CRUD operations with subject assignment
- Class scheduling with course, subject, lecturer, date, time, and location
- Attendance marking as PRESENT, ABSENT, or LATE
- Attendance update support for existing records
- Attendance reports filterable by student, course, subject, and date range

## Project Structure

```text
sams/
  database/
    sams_schema.sql
  src/
    main/
      java/
        lk/ijse/sams/
          App.java
          controller/
          dao/
          dto/
          entity/
          service/
          util/
      resources/
        css/
          style.css
  pom.xml
  README.md
```

## Architecture

```text
JavaFX UI
   |
   v
Controllers
   |
   v
Services
   |
   v
DAO Classes
   |
   v
MySQL Database
```

## Database Design Summary

Main database tables:

- `users`
- `courses`
- `subjects`
- `students`
- `lecturers`
- `lecturer_subjects`
- `class_sessions`
- `attendance`

Important relationships:

- One course has many subjects.
- One course has many students.
- One lecturer can teach many subjects.
- One class session belongs to one course, one subject, and one lecturer.
- One attendance record belongs to one student and one class session.
- The attendance table prevents duplicate attendance for the same student and same class session.

## Setup Instructions

1. Clone or download this repository.

2. Open the project folder in an IDE such as IntelliJ IDEA, NetBeans, or Eclipse.

3. Make sure Java 17 or newer is installed.

4. Make sure MySQL Server is installed and running.

5. Open the database connection file:

   ```text
   src/main/java/lk/ijse/sams/util/DBConnection.java
   ```

6. Update the database username and password if your MySQL credentials are different:

   ```java
   String username = "root";
   String password = "Sgic@2030";
   ```

7. Import the database script explained in the next section.

8. Run the application using Maven:

   ```bash
   mvn javafx:run
   ```

   If Maven is not available globally, run the project from the IDE using the Maven JavaFX plugin.

## Database Import Instructions

1. Open MySQL Workbench or another MySQL client.

2. Open this SQL file:

   ```text
   database/sams_schema.sql
   ```

3. Run the full script.

4. The script will:

   - Drop the existing `sams_db` database if it exists.
   - Create a new `sams_db` database.
   - Create all required tables.
   - Add sample users, courses, subjects, students, lecturers, schedules, and attendance records.

## Default Login Credentials

| Role | Username | Password |

| Admin | `admin` | `admin123` |
| Lecturer | `lecturer1` | `lec123` |
| Lecturer | `lecturer2` | `lec123` |

## Screenshots

### Login Screen

![Login Screen](screenshots/login.png)

### Admin Dashboard

![Admin Dashboard](screenshots/admin-dashboard.png)

### Student Management

![Student Management](screenshots/student-management.png)

### Attendance Marking

![Attendance Marking](screenshots/attendance-marking.png)

### Attendance Reports

![Attendance Reports](screenshots/attendance-report.png)

## Coursework Notes

This project was built according to the coursework requirements:

- Layered architecture
- MySQL relational database
- JavaFX user interface
- JDBC database connectivity
- Role-based login
- CRUD operations
- Class scheduling
- Attendance marking
- Attendance reporting

## Author

Anjula Viduranga 
NIC - 200202800480
