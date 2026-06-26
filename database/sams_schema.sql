DROP DATABASE IF EXISTS sams_db;
CREATE DATABASE sams_db;
USE sams_db;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'LECTURER') NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    course_name VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    subject_code VARCHAR(20) NOT NULL UNIQUE,
    subject_name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_subject_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    registration_no VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    course_id INT NOT NULL,
    CONSTRAINT fk_student_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE lecturers (
    lecturer_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    CONSTRAINT fk_lecturer_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE lecturer_subjects (
    lecturer_id INT NOT NULL,
    subject_id INT NOT NULL,
    PRIMARY KEY (lecturer_id, subject_id),
    CONSTRAINT fk_lecturer_subject_lecturer
        FOREIGN KEY (lecturer_id)
        REFERENCES lecturers(lecturer_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_lecturer_subject_subject
        FOREIGN KEY (subject_id)
        REFERENCES subjects(subject_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE class_sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    subject_id INT NOT NULL,
    lecturer_id INT NOT NULL,
    class_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    location VARCHAR(50),
    CONSTRAINT fk_session_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_session_subject
        FOREIGN KEY (subject_id)
        REFERENCES subjects(subject_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_session_lecturer
        FOREIGN KEY (lecturer_id)
        REFERENCES lecturers(lecturer_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    student_id INT NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'LATE') NOT NULL,
    remarks VARCHAR(255),
    marked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_attendance_session_student
        UNIQUE (session_id, student_id),
    CONSTRAINT fk_attendance_session
        FOREIGN KEY (session_id)
        REFERENCES class_sessions(session_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id)
        REFERENCES students(student_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

INSERT INTO users (username, password, role, active) VALUES
('admin', 'admin123', 'ADMIN', TRUE),
('lecturer1', 'lec123', 'LECTURER', TRUE),
('lecturer2', 'lec123', 'LECTURER', TRUE);

INSERT INTO courses (course_code, course_name, description) VALUES
('CMJD', 'Comprehensive Master Java Developer', 'Java software engineering programme'),
('GDSE', 'Graduate Diploma in Software Engineering', 'Software engineering diploma programme');

INSERT INTO subjects (course_id, subject_code, subject_name) VALUES
(1, 'OOP', 'Object-Oriented Programming'),
(1, 'DBMS', 'Database Management Systems'),
(1, 'JAVA-FX', 'JavaFX Application Development'),
(2, 'PF', 'Programming Fundamentals'),
(2, 'WEB', 'Web Development');

INSERT INTO students (registration_no, full_name, email, phone, course_id) VALUES
('CMJD-001', 'Kamal Perera', 'kamal@ijse.lk', '0771234567', 1),
('CMJD-002', 'Nimal Fernando', 'nimal@ijse.lk', '0772345678', 1),
('CMJD-003', 'Saman Kumara', 'saman@ijse.lk', '0773456789', 1),
('GDSE-001', 'Dilini Silva', 'dilini@ijse.lk', '0774567890', 2),
('GDSE-002', 'Kasun Jayasuriya', 'kasun@ijse.lk', '0775678901', 2);

INSERT INTO lecturers (user_id, full_name, email, phone) VALUES
(2, 'Anuradha Wijesinghe', 'anuradha@ijse.lk', '0711111111'),
(3, 'Tharindu Bandara', 'tharindu@ijse.lk', '0722222222');

INSERT INTO lecturer_subjects (lecturer_id, subject_id) VALUES
(1, 1),
(1, 2),
(2, 3),
(2, 4),
(2, 5);

INSERT INTO class_sessions (
    course_id,
    subject_id,
    lecturer_id,
    class_date,
    start_time,
    end_time,
    location
) VALUES
(1, 1, 1, '2026-06-01', '09:00:00', '11:00:00', 'Lab A'),
(1, 2, 1, '2026-06-02', '13:00:00', '15:00:00', 'Lab B'),
(1, 3, 2, '2026-06-03', '10:00:00', '12:00:00', 'Lab C'),
(2, 4, 2, '2026-06-04', '08:30:00', '10:30:00', 'Room 201');

INSERT INTO attendance (session_id, student_id, status, remarks) VALUES
(1, 1, 'PRESENT', 'On time'),
(1, 2, 'LATE', 'Arrived 15 minutes late'),
(1, 3, 'ABSENT', 'No reason given'),
(2, 1, 'PRESENT', NULL),
(2, 2, 'PRESENT', NULL),
(3, 1, 'LATE', 'Network issue'),
(3, 3, 'PRESENT', NULL),
(4, 4, 'PRESENT', NULL),
(4, 5, 'ABSENT', 'Medical leave');