package lk.ijse.sams.dao;

import lk.ijse.sams.entity.Student;
import lk.ijse.sams.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO class for student table operations.
public class StudentDAO {
    public boolean save(Student student) throws SQLException {
        String sql = "INSERT INTO students (registration_no, full_name, email, phone, course_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            fill(statement, student);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean update(Student student) throws SQLException {
        String sql = "UPDATE students SET registration_no = ?, full_name = ?, email = ?, phone = ?, course_id = ? WHERE student_id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            fill(statement, student);
            statement.setInt(6, student.getStudentId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int studentId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("DELETE FROM students WHERE student_id = ?")) {
            statement.setInt(1, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM students ORDER BY registration_no");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                students.add(map(resultSet));
            }
        }
        return students;
    }

    public List<Student> findByCourse(int courseId) throws SQLException {
        List<Student> students = new ArrayList<>();
        // Attendance marking loads the student list from the selected class session's course.
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM students WHERE course_id = ? ORDER BY registration_no")) {
            statement.setInt(1, courseId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                students.add(map(resultSet));
            }
        }
        return students;
    }

    public Student findByRegistrationNo(String registrationNo) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM students WHERE registration_no = ?")) {
            statement.setString(1, registrationNo);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? map(resultSet) : null;
        }
    }

    // Reuses parameter binding for both insert and update statements.
    private void fill(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getRegistrationNo());
        statement.setString(2, student.getFullName());
        statement.setString(3, student.getEmail());
        statement.setString(4, student.getPhone());
        statement.setInt(5, student.getCourseId());
    }

    // Convert the current ResultSet row into a Student entity.
    private Student map(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getInt("student_id"),
                resultSet.getString("registration_no"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getInt("course_id")
        );
    }

    private Connection connection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }
}
