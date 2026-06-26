package lk.ijse.sams.service;

import lk.ijse.sams.dao.LecturerDAO;
import lk.ijse.sams.dao.UserDAO;
import lk.ijse.sams.entity.Lecturer;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

// Service class for lecturer profiles, login accounts, and subject assignments.
public class LecturerService {
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final UserDAO userDAO = new UserDAO();

    public boolean saveLecturer(String username, String password, Lecturer lecturer, List<Integer> subjectIds) throws SQLException {
        // Lecturer profile creation also creates a matching user account for login.
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("Username and password are required for lecturer login.");
        }
        validate(lecturer);
        validateSubjectAssignments(subjectIds);
        int userId = userDAO.saveLecturerUser(username.trim(), password);
        lecturer.setUserId(userId);
        int lecturerId = lecturerDAO.save(lecturer);
        lecturer.setLecturerId(lecturerId);
        // Subject assignments are saved after the lecturer id is generated.
        lecturerDAO.assignSubjects(lecturer.getLecturerId(), subjectIds);
        return true;
    }

    public boolean updateLecturer(Lecturer lecturer, List<Integer> subjectIds) throws SQLException {
        validate(lecturer);
        validateSubjectAssignments(subjectIds);
        boolean updated = lecturerDAO.update(lecturer);
        lecturerDAO.assignSubjects(lecturer.getLecturerId(), subjectIds);
        return updated;
    }

    public boolean deleteLecturer(int lecturerId) throws SQLException {
        return lecturerDAO.delete(lecturerId);
    }

    public List<Lecturer> getAllLecturers() throws SQLException {
        return lecturerDAO.findAll();
    }

    public Lecturer getByUserId(int userId) throws SQLException {
        return lecturerDAO.findByUserId(userId);
    }

    public List<Integer> getSubjectIds(int lecturerId) throws SQLException {
        return lecturerDAO.findSubjectIds(lecturerId);
    }

    private void validate(Lecturer lecturer) {
        // Name is required because it is displayed in schedule assignment controls.
        if (ValidationUtil.isBlank(lecturer.getFullName())) {
            throw new IllegalArgumentException("Lecturer full name is required.");
        }
    }

    private void validateSubjectAssignments(List<Integer> subjectIds) {
        if (subjectIds == null || subjectIds.isEmpty()) {
            throw new IllegalArgumentException("Assign at least one subject to the lecturer.");
        }
    }
}
