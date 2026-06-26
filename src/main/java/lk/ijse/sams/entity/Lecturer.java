package lk.ijse.sams.entity;

// Entity class representing one row in the lecturers table.
public class Lecturer {
    private int lecturerId;
    private int userId;
    private String fullName;
    private String email;
    private String phone;

    public Lecturer() {
    }

    public Lecturer(int lecturerId, int userId, String fullName, String email, String phone) {
        this.lecturerId = lecturerId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public int getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(int lecturerId) {
        this.lecturerId = lecturerId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    @Override
    public String toString() {
        return fullName;
    }
}
