package lk.ijse.sams.dto;

import java.time.LocalDate;

// DTO used by the report screen to carry joined data from several tables.
public class AttendanceReportDTO {
    private String registrationNo;
    private String studentName;
    private String courseName;
    private String subjectName;
    private LocalDate classDate;
    private String status;

    public AttendanceReportDTO(String registrationNo, String studentName, String courseName, String subjectName,
                               LocalDate classDate, String status) {
        this.registrationNo = registrationNo;
        this.studentName = studentName;
        this.courseName = courseName;
        this.subjectName = subjectName;
        this.classDate = classDate;
        this.status = status;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public LocalDate getClassDate() {
        return classDate;
    }

    public String getStatus() {
        return status;
    }
}
