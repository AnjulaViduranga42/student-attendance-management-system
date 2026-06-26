package lk.ijse.sams.service;

import lk.ijse.sams.dao.StudentDAO;
import lk.ijse.sams.entity.Student;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class StudentService {
    private final StudentDAO studentDAO = new StudentDAO();

    public boolean saveStudent(Student student) throws SQLException {
        validate(student);
        Student existing = studentDAO.findByRegistrationNo(student.getRegistrationNo());
        if (existing != null) {
            throw new IllegalArgumentException("Registration number already exists.");
        }
        return studentDAO.save(student);
    }

    public boolean updateStudent(Student student) throws SQLException {
        validate(student);
        Student existing = studentDAO.findByRegistrationNo(student.getRegistrationNo());
        if (existing != null && existing.getStudentId() != student.getStudentId()) {
            throw new IllegalArgumentException("Registration number already exists.");
        }
        return studentDAO.update(student);
    }

    public boolean deleteStudent(int studentId) throws SQLException {
        return studentDAO.delete(studentId);
    }

    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.findAll();
    }

    public List<Student> getStudentsByCourse(int courseId) throws SQLException {
        return studentDAO.findByCourse(courseId);
    }

    private void validate(Student student) {
        if (ValidationUtil.isBlank(student.getRegistrationNo()) || ValidationUtil.isBlank(student.getFullName())
                || student.getCourseId() <= 0) {
            throw new IllegalArgumentException("Registration number, name, and course are required.");
        }
    }
}
