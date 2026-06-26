package lk.ijse.sams.service;

import lk.ijse.sams.dao.StudentDAO;
import lk.ijse.sams.entity.Student;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

// Service class for student business rules and duplicate registration checks.
public class StudentService {
    private final StudentDAO studentDAO = new StudentDAO();

    public boolean saveStudent(Student student) throws SQLException {
        validate(student);
        // Registration number is unique, so check before insert for a clearer error message.
        Student existing = studentDAO.findByRegistrationNo(student.getRegistrationNo());
        if (existing != null) {
            throw new IllegalArgumentException("Registration number already exists.");
        }
        return studentDAO.save(student);
    }

    public boolean updateStudent(Student student) throws SQLException {
        validate(student);
        // Allow the selected student to keep their own registration number during update.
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
        // A student must be identifiable and enrolled in a course.
        if (ValidationUtil.isBlank(student.getRegistrationNo()) || ValidationUtil.isBlank(student.getFullName())
                || student.getCourseId() <= 0) {
            throw new IllegalArgumentException("Registration number, name, and course are required.");
        }
    }
}
