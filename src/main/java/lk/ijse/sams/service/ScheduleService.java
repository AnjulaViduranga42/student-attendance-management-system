package lk.ijse.sams.service;

import lk.ijse.sams.dao.ClassSessionDAO;
import lk.ijse.sams.entity.ClassSession;

import java.sql.SQLException;
import java.util.List;

public class ScheduleService {
    private final ClassSessionDAO classSessionDAO = new ClassSessionDAO();

    public boolean saveSession(ClassSession session) throws SQLException {
        validate(session);
        return classSessionDAO.save(session);
    }

    public boolean updateSession(ClassSession session) throws SQLException {
        validate(session);
        return classSessionDAO.update(session);
    }

    public boolean deleteSession(int sessionId) throws SQLException {
        return classSessionDAO.delete(sessionId);
    }

    public List<ClassSession> getAllSessions() throws SQLException {
        return classSessionDAO.findAll();
    }

    public List<ClassSession> getSessionsByLecturer(int lecturerId) throws SQLException {
        return classSessionDAO.findByLecturer(lecturerId);
    }

    private void validate(ClassSession session) {
        if (session.getCourseId() <= 0 || session.getSubjectId() <= 0 || session.getLecturerId() <= 0
                || session.getClassDate() == null || session.getStartTime() == null || session.getEndTime() == null) {
            throw new IllegalArgumentException("Course, subject, lecturer, date, start time, and end time are required.");
        }
        if (!session.getEndTime().isAfter(session.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
    }
}
