package lk.ijse.sams.service;

import lk.ijse.sams.dao.ClassSessionDAO;
import lk.ijse.sams.dao.LecturerDAO;
import lk.ijse.sams.dao.SubjectDAO;
import lk.ijse.sams.entity.ClassSession;
import lk.ijse.sams.entity.Subject;

import java.sql.SQLException;
import java.util.List;

// Service class for class session scheduling rules.
public class ScheduleService {
    private final ClassSessionDAO classSessionDAO = new ClassSessionDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();
    private final LecturerDAO lecturerDAO = new LecturerDAO();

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

    private void validate(ClassSession session) throws SQLException {
        // A class session must connect course, subject, lecturer, date, and time details.
        if (session.getCourseId() <= 0 || session.getSubjectId() <= 0 || session.getLecturerId() <= 0
                || session.getClassDate() == null || session.getStartTime() == null || session.getEndTime() == null) {
            throw new IllegalArgumentException("Course, subject, lecturer, date, start time, and end time are required.");
        }
        // Prevent impossible schedules such as 11:00 to 09:00.
        if (!session.getEndTime().isAfter(session.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        Subject subject = subjectDAO.findById(session.getSubjectId());
        if (subject == null || subject.getCourseId() != session.getCourseId()) {
            throw new IllegalArgumentException("Selected subject must belong to the selected course.");
        }
        if (!lecturerDAO.findSubjectIds(session.getLecturerId()).contains(session.getSubjectId())) {
            throw new IllegalArgumentException("Selected lecturer is not assigned to teach the selected subject.");
        }
    }
}
