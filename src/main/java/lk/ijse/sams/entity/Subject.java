package lk.ijse.sams.entity;

// Entity class representing one row in the subjects table.
public class Subject {
    private int subjectId;
    private int courseId;
    private String subjectCode;
    private String subjectName;

    public Subject() {
    }

    public Subject(int subjectId, int courseId, String subjectCode, String subjectName) {
        this.subjectId = subjectId;
        this.courseId = courseId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    @Override
    public String toString() {
        return subjectCode + " - " + subjectName;
    }
}
