package lk.ijse.sams.dao;

import lk.ijse.sams.entity.ClassSession;
import lk.ijse.sams.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassSessionDAO {
    public boolean save(ClassSession session) throws SQLException {
        String sql = "INSERT INTO class_sessions (course_id, subject_id, lecturer_id, class_date, start_time, end_time, location) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            fill(statement, session);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean update(ClassSession session) throws SQLException {
        String sql = "UPDATE class_sessions SET course_id = ?, subject_id = ?, lecturer_id = ?, class_date = ?, start_time = ?, end_time = ?, location = ? WHERE session_id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            fill(statement, session);
            statement.setInt(8, session.getSessionId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int sessionId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("DELETE FROM class_sessions WHERE session_id = ?")) {
            statement.setInt(1, sessionId);
            return statement.executeUpdate() > 0;
        }
    }

    public List<ClassSession> findAll() throws SQLException {
        return findBySql("SELECT * FROM class_sessions ORDER BY class_date DESC, start_time DESC", 0);
    }

    public List<ClassSession> findByLecturer(int lecturerId) throws SQLException {
        return findBySql("SELECT * FROM class_sessions WHERE lecturer_id = ? ORDER BY class_date DESC, start_time DESC", lecturerId);
    }

    private List<ClassSession> findBySql(String sql, int lecturerId) throws SQLException {
        List<ClassSession> sessions = new ArrayList<>();
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            if (lecturerId > 0) {
                statement.setInt(1, lecturerId);
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                sessions.add(map(resultSet));
            }
        }
        return sessions;
    }

    private void fill(PreparedStatement statement, ClassSession session) throws SQLException {
        statement.setInt(1, session.getCourseId());
        statement.setInt(2, session.getSubjectId());
        statement.setInt(3, session.getLecturerId());
        statement.setDate(4, Date.valueOf(session.getClassDate()));
        statement.setTime(5, Time.valueOf(session.getStartTime()));
        statement.setTime(6, Time.valueOf(session.getEndTime()));
        statement.setString(7, session.getLocation());
    }

    private ClassSession map(ResultSet resultSet) throws SQLException {
        return new ClassSession(
                resultSet.getInt("session_id"),
                resultSet.getInt("course_id"),
                resultSet.getInt("subject_id"),
                resultSet.getInt("lecturer_id"),
                resultSet.getDate("class_date").toLocalDate(),
                resultSet.getTime("start_time").toLocalTime(),
                resultSet.getTime("end_time").toLocalTime(),
                resultSet.getString("location")
        );
    }

    private Connection connection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }
}
