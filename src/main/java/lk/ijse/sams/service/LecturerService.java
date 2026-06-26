package lk.ijse.sams.service;

import lk.ijse.sams.dao.LecturerDAO;
import lk.ijse.sams.dao.UserDAO;
import lk.ijse.sams.entity.Lecturer;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class LecturerService {
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final UserDAO userDAO = new UserDAO();

    public boolean saveLecturer(String username, String password, Lecturer lecturer, List<Integer> subjectIds) throws SQLException {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("Username and password are required for lecturer login.");
        }
        validate(lecturer);
        int userId = userDAO.saveLecturerUser(username.trim(), password);
        lecturer.setUserId(userId);
        int lecturerId = lecturerDAO.save(lecturer);
        lecturer.setLecturerId(lecturerId);
        lecturerDAO.assignSubjects(lecturer.getLecturerId(), subjectIds);
        return true;
    }

    public boolean updateLecturer(Lecturer lecturer, List<Integer> subjectIds) throws SQLException {
        validate(lecturer);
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
        if (ValidationUtil.isBlank(lecturer.getFullName())) {
            throw new IllegalArgumentException("Lecturer full name is required.");
        }
    }
}
