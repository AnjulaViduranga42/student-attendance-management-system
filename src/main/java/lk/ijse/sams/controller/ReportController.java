package lk.ijse.sams.controller;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lk.ijse.sams.dto.AttendanceReportDTO;
import lk.ijse.sams.entity.Course;
import lk.ijse.sams.entity.Student;
import lk.ijse.sams.entity.Subject;
import lk.ijse.sams.service.AttendanceService;
import lk.ijse.sams.service.CourseService;
import lk.ijse.sams.service.StudentService;
import lk.ijse.sams.util.AlertUtil;

// Controller for attendance report filters and result table.
public class ReportController {
    private final AttendanceService attendanceService = new AttendanceService();
    private final StudentService studentService = new StudentService();
    private final CourseService courseService = new CourseService();
    private final ComboBox<Student> studentCombo = new ComboBox<>();
    private final ComboBox<Course> courseCombo = new ComboBox<>();
    private final ComboBox<Subject> subjectCombo = new ComboBox<>();
    private final DatePicker fromDatePicker = new DatePicker();
    private final DatePicker toDatePicker = new DatePicker();
    private final TableView<AttendanceReportDTO> table = new TableView<>();

    public Parent getView() {
        // Report rows come from a DTO because the table displays joined data from many tables.
        table.getColumns().setAll(column("Reg No", "registrationNo"), column("Student", "studentName"),
                column("Course", "courseName"), column("Subject", "subjectName"), column("Date", "classDate"),
                column("Status", "status"));

        Button search = new Button("Search");
        Button clear = new Button("Clear Filters");
        search.setOnAction(event -> search());
        clear.setOnAction(event -> clear());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Student"), studentCombo, new Label("Course"), courseCombo);
        form.addRow(1, new Label("Subject"), subjectCombo, new Label("From"), fromDatePicker);
        form.addRow(2, new Label("To"), toDatePicker);

        VBox root = new VBox(12, new Label("Attendance Reports"), form, new HBox(8, search, clear), table);
        root.setPadding(new Insets(18));
        loadFilters();
        search();
        return root;
    }

    private void search() {
        try {
            // Null values mean "no filter" for that field.
            Student student = studentCombo.getValue();
            Course course = courseCombo.getValue();
            Subject subject = subjectCombo.getValue();
            table.setItems(FXCollections.observableArrayList(attendanceService.getReport(
                    student == null ? null : student.getStudentId(),
                    course == null ? null : course.getCourseId(),
                    subject == null ? null : subject.getSubjectId(),
                    fromDatePicker.getValue(),
                    toDatePicker.getValue()
            )));
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void clear() {
        studentCombo.setValue(null);
        courseCombo.setValue(null);
        subjectCombo.setValue(null);
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        search();
    }

    private void loadFilters() {
        try {
            // Load all filter options once when the report screen opens.
            studentCombo.setItems(FXCollections.observableArrayList(studentService.getAllStudents()));
            courseCombo.setItems(FXCollections.observableArrayList(courseService.getAllCourses()));
            subjectCombo.setItems(FXCollections.observableArrayList(courseService.getAllSubjects()));
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private <T> TableColumn<T, Object> column(String title, String property) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
