package lk.ijse.sams.entity;

// Entity class representing one row in the students table.
public class Student {
    private int studentId;
    private String registrationNo;
    private String fullName;
    private String email;
    private String phone;
    private int courseId;

    public Student() {
    }

    public Student(int studentId, String registrationNo, String fullName, String email, String phone, int courseId) {
        this.studentId = studentId;
        this.registrationNo = registrationNo;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.courseId = courseId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    @Override
    public String toString() {
        return registrationNo + " - " + fullName;
    }
}
