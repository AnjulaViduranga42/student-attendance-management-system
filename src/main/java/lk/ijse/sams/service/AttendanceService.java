package lk.ijse.sams.service;

import lk.ijse.sams.dao.AttendanceDAO;
import lk.ijse.sams.dto.AttendanceReportDTO;
import lk.ijse.sams.entity.Attendance;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Service class for attendance marking and report retrieval.
public class AttendanceService {
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    public boolean markAttendance(Attendance attendance) throws SQLException {
        // Attendance requires one selected session, one selected student, and one valid status.
        if (attendance.getSessionId() <= 0 || attendance.getStudentId() <= 0 || ValidationUtil.isBlank(attendance.getStatus())) {
            throw new IllegalArgumentException("Session, student, and attendance status are required.");
        }
        return attendanceDAO.saveOrUpdate(attendance);
    }

    public Attendance findAttendance(int sessionId, int studentId) throws SQLException {
        return attendanceDAO.findBySessionAndStudent(sessionId, studentId);
    }

    public List<AttendanceReportDTO> getReport(Integer studentId, Integer courseId, Integer subjectId,
                                               LocalDate fromDate, LocalDate toDate) throws SQLException {
        return attendanceDAO.findReport(studentId, courseId, subjectId, fromDate, toDate);
    }
}
