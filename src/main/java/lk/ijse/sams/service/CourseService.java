package lk.ijse.sams.service;

import lk.ijse.sams.dao.CourseDAO;
import lk.ijse.sams.dao.SubjectDAO;
import lk.ijse.sams.entity.Course;
import lk.ijse.sams.entity.Subject;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

// Service class for course and subject business rules.
public class CourseService {
    private final CourseDAO courseDAO = new CourseDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();

    public boolean saveCourse(Course course) throws SQLException {
        validateCourse(course);
        return courseDAO.save(course);
    }

    public boolean updateCourse(Course course) throws SQLException {
        validateCourse(course);
        return courseDAO.update(course);
    }

    public boolean deleteCourse(int courseId) throws SQLException {
        return courseDAO.delete(courseId);
    }

    public List<Course> getAllCourses() throws SQLException {
        return courseDAO.findAll();
    }

    public boolean saveSubject(Subject subject) throws SQLException {
        validateSubject(subject);
        return subjectDAO.save(subject);
    }

    public boolean updateSubject(Subject subject) throws SQLException {
        validateSubject(subject);
        return subjectDAO.update(subject);
    }

    public boolean deleteSubject(int subjectId) throws SQLException {
        return subjectDAO.delete(subjectId);
    }

    public List<Subject> getAllSubjects() throws SQLException {
        return subjectDAO.findAll();
    }

    public List<Subject> getSubjectsByCourse(int courseId) throws SQLException {
        return subjectDAO.findByCourse(courseId);
    }

    private void validateCourse(Course course) {
        // Course code and name are mandatory because they identify the course in UI lists.
        if (ValidationUtil.isBlank(course.getCourseCode()) || ValidationUtil.isBlank(course.getCourseName())) {
            throw new IllegalArgumentException("Course code and name are required.");
        }
    }

    private void validateSubject(Subject subject) {
        // A subject must always belong to a valid course.
        if (subject.getCourseId() <= 0 || ValidationUtil.isBlank(subject.getSubjectCode())
                || ValidationUtil.isBlank(subject.getSubjectName())) {
            throw new IllegalArgumentException("Course, subject code, and subject name are required.");
        }
    }
}
