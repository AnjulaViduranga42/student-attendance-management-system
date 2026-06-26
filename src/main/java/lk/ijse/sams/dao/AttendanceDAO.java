package lk.ijse.sams.dao;

import lk.ijse.sams.dto.AttendanceReportDTO;
import lk.ijse.sams.entity.Attendance;
import lk.ijse.sams.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO class for attendance marking and attendance report queries.
public class AttendanceDAO {
    public boolean saveOrUpdate(Attendance attendance) throws SQLException {
        // MySQL upsert supports both first-time marking and later correction of the same record.
        String sql = """
                INSERT INTO attendance (session_id, student_id, status, remarks)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks), marked_at = CURRENT_TIMESTAMP
                """;
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, attendance.getSessionId());
            statement.setInt(2, attendance.getStudentId());
            statement.setString(3, attendance.getStatus());
            statement.setString(4, attendance.getRemarks());
            return statement.executeUpdate() > 0;
        }
    }

    public Attendance findBySessionAndStudent(int sessionId, int studentId) throws SQLException {
        String sql = "SELECT * FROM attendance WHERE session_id = ? AND student_id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setInt(1, sessionId);
            statement.setInt(2, studentId);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? map(resultSet) : null;
        }
    }

    public List<AttendanceReportDTO> findReport(Integer studentId, Integer courseId, Integer subjectId,
                                                LocalDate fromDate, LocalDate toDate) throws SQLException {
        // Build optional filters safely with PreparedStatement parameters.
        StringBuilder sql = new StringBuilder("""
                SELECT st.registration_no, st.full_name AS student_name, c.course_name, s.subject_name,
                       cs.class_date, a.status
                FROM attendance a
                JOIN students st ON a.student_id = st.student_id
                JOIN class_sessions cs ON a.session_id = cs.session_id
                JOIN courses c ON cs.course_id = c.course_id
                JOIN subjects s ON cs.subject_id = s.subject_id
                WHERE 1 = 1
                """);
        List<Object> values = new ArrayList<>();
        if (studentId != null) {
            sql.append(" AND st.student_id = ?");
            values.add(studentId);
        }
        if (courseId != null) {
            sql.append(" AND c.course_id = ?");
            values.add(courseId);
        }
        if (subjectId != null) {
            sql.append(" AND s.subject_id = ?");
            values.add(subjectId);
        }
        if (fromDate != null) {
            sql.append(" AND cs.class_date >= ?");
            values.add(Date.valueOf(fromDate));
        }
        if (toDate != null) {
            sql.append(" AND cs.class_date <= ?");
            values.add(Date.valueOf(toDate));
        }
        sql.append(" ORDER BY cs.class_date DESC, st.registration_no");

        List<AttendanceReportDTO> reports = new ArrayList<>();
        try (PreparedStatement statement = connection().prepareStatement(sql.toString())) {
            // Bind values in the same order the optional filters were appended.
            for (int i = 0; i < values.size(); i++) {
                statement.setObject(i + 1, values.get(i));
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                reports.add(new AttendanceReportDTO(
                        resultSet.getString("registration_no"),
                        resultSet.getString("student_name"),
                        resultSet.getString("course_name"),
                        resultSet.getString("subject_name"),
                        resultSet.getDate("class_date").toLocalDate(),
                        resultSet.getString("status")
                ));
            }
        }
        return reports;
    }

    // Convert the current ResultSet row into an Attendance entity.
    private Attendance map(ResultSet resultSet) throws SQLException {
        Timestamp markedAt = resultSet.getTimestamp("marked_at");
        return new Attendance(
                resultSet.getInt("attendance_id"),
                resultSet.getInt("session_id"),
                resultSet.getInt("student_id"),
                resultSet.getString("status"),
                resultSet.getString("remarks"),
                markedAt == null ? null : markedAt.toLocalDateTime()
        );
    }

    private Connection connection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }
}
