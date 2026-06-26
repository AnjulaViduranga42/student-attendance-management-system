package lk.ijse.sams.dao;

import lk.ijse.sams.entity.Course;
import lk.ijse.sams.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO class for course table operations.
public class CourseDAO {
    public boolean save(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_code, course_name, description) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setString(1, course.getCourseCode());
            statement.setString(2, course.getCourseName());
            statement.setString(3, course.getDescription());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean update(Course course) throws SQLException {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, description = ? WHERE course_id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setString(1, course.getCourseCode());
            statement.setString(2, course.getCourseName());
            statement.setString(3, course.getDescription());
            statement.setInt(4, course.getCourseId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int courseId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("DELETE FROM courses WHERE course_id = ?")) {
            statement.setInt(1, courseId);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Course> findAll() throws SQLException {
        List<Course> courses = new ArrayList<>();
        // Ordering improves readability in ComboBox and TableView controls.
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM courses ORDER BY course_code");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                courses.add(map(resultSet));
            }
        }
        return courses;
    }

    public Course findById(int courseId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM courses WHERE course_id = ?")) {
            statement.setInt(1, courseId);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? map(resultSet) : null;
        }
    }

    // Convert the current ResultSet row into a Course entity.
    private Course map(ResultSet resultSet) throws SQLException {
        return new Course(
                resultSet.getInt("course_id"),
                resultSet.getString("course_code"),
                resultSet.getString("course_name"),
                resultSet.getString("description")
        );
    }

    // Use the shared connection utility so connection details stay centralized.
    private Connection connection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }
}
