package lk.ijse.sams.entity;

import java.time.LocalDateTime;

// Entity class representing one student's attendance record for one class session.
public class Attendance {
    private int attendanceId;
    private int sessionId;
    private int studentId;
    private String status;
    private String remarks;
    private LocalDateTime markedAt;

    public Attendance() {
    }

    public Attendance(int attendanceId, int sessionId, int studentId, String status, String remarks, LocalDateTime markedAt) {
        this.attendanceId = attendanceId;
        this.sessionId = sessionId;
        this.studentId = studentId;
        this.status = status;
        this.remarks = remarks;
        this.markedAt = markedAt;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getMarkedAt() {
        return markedAt;
    }

    public void setMarkedAt(LocalDateTime markedAt) {
        this.markedAt = markedAt;
    }
}
