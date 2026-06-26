package lk.ijse.sams.dao;

import lk.ijse.sams.entity.Subject;
import lk.ijse.sams.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO class for subject table operations.
public class SubjectDAO {
    public boolean save(Subject subject) throws SQLException {
        String sql = "INSERT INTO subjects (course_id, subject_code, subject_name) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, subject.getCourseId());
            statement.setString(2, subject.getSubjectCode());
            statement.setString(3, subject.getSubjectName());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean update(Subject subject) throws SQLException {
        String sql = "UPDATE subjects SET course_id = ?, subject_code = ?, subject_name = ? WHERE subject_id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, subject.getCourseId());
            statement.setString(2, subject.getSubjectCode());
            statement.setString(3, subject.getSubjectName());
            statement.setInt(4, subject.getSubjectId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int subjectId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("DELETE FROM subjects WHERE subject_id = ?")) {
            statement.setInt(1, subjectId);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Subject> findAll() throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM subjects ORDER BY subject_code");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                subjects.add(map(resultSet));
            }
        }
        return subjects;
    }

    public List<Subject> findByCourse(int courseId) throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        // Used when a screen needs only the subjects attached to one course.
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM subjects WHERE course_id = ? ORDER BY subject_code")) {
            statement.setInt(1, courseId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                subjects.add(map(resultSet));
            }
        }
        return subjects;
    }

    public Subject findById(int subjectId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM subjects WHERE subject_id = ?")) {
            statement.setInt(1, subjectId);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? map(resultSet) : null;
        }
    }

    // Convert the current ResultSet row into a Subject entity.
    private Subject map(ResultSet resultSet) throws SQLException {
        return new Subject(
                resultSet.getInt("subject_id"),
                resultSet.getInt("course_id"),
                resultSet.getString("subject_code"),
                resultSet.getString("subject_name")
        );
    }

    // Use the shared connection utility so connection details stay centralized.
    private Connection connection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }
}
