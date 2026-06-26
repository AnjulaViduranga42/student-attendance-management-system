package lk.ijse.sams.controller;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lk.ijse.sams.entity.Attendance;
import lk.ijse.sams.entity.ClassSession;
import lk.ijse.sams.entity.Lecturer;
import lk.ijse.sams.entity.Student;
import lk.ijse.sams.service.AttendanceService;
import lk.ijse.sams.service.LecturerService;
import lk.ijse.sams.service.ScheduleService;
import lk.ijse.sams.service.StudentService;
import lk.ijse.sams.util.AlertUtil;
import lk.ijse.sams.util.SceneNavigator;

// Controller for lecturer attendance marking and updates.
public class AttendanceController {
    private final AttendanceService attendanceService = new AttendanceService();
    private final ScheduleService scheduleService = new ScheduleService();
    private final LecturerService lecturerService = new LecturerService();
    private final StudentService studentService = new StudentService();
    private final ComboBox<ClassSession> sessionCombo = new ComboBox<>();
    private final TableView<Student> studentTable = new TableView<>();
    private final ComboBox<String> statusCombo = new ComboBox<>();
    private final TextField remarksField = new TextField();

    public Parent getView() {
        // Students are loaded after a lecturer selects one of their assigned class sessions.
        studentTable.getColumns().setAll(column("ID", "studentId"), column("Reg No", "registrationNo"), column("Name", "fullName"));
        studentTable.getSelectionModel().selectedItemProperty().addListener((obs, old, student) -> loadExistingAttendance(student));

        sessionCombo.setOnAction(event -> loadStudentsForSession());
        statusCombo.setItems(FXCollections.observableArrayList("PRESENT", "ABSENT", "LATE"));
        statusCombo.setValue("PRESENT");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Class Session"), sessionCombo);
        form.addRow(1, new Label("Status"), statusCombo);
        form.addRow(2, new Label("Remarks"), remarksField);

        Button mark = new Button("Mark / Update Attendance");
        mark.setOnAction(event -> markAttendance());

        VBox root = new VBox(12, new Label("Attendance Management"), form, new HBox(8, mark), studentTable);
        root.setPadding(new Insets(18));
        loadSessions();
        return root;
    }

    private void markAttendance() {
        ClassSession session = sessionCombo.getValue();
        Student student = studentTable.getSelectionModel().getSelectedItem();
        if (session == null || student == null) {
            AlertUtil.showError("Select a class session and a student.");
            return;
        }
        try {
            // saveOrUpdate lets lecturers correct a previous mark without creating duplicate rows.
            attendanceService.markAttendance(new Attendance(0, session.getSessionId(), student.getStudentId(),
                    statusCombo.getValue(), remarksField.getText(), null));
            AlertUtil.showInfo("Attendance saved.");
            loadExistingAttendance(student);
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void loadSessions() {
        try {
            Lecturer lecturer = lecturerService.getByUserId(SceneNavigator.getLoggedUser().getUserId());
            sessionCombo.setItems(FXCollections.observableArrayList(scheduleService.getSessionsByLecturer(lecturer.getLecturerId())));
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void loadStudentsForSession() {
        ClassSession session = sessionCombo.getValue();
        if (session == null) {
            return;
        }
        try {
            // Only students enrolled in the class session's course should appear for marking.
            studentTable.setItems(FXCollections.observableArrayList(studentService.getStudentsByCourse(session.getCourseId())));
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void loadExistingAttendance(Student student) {
        ClassSession session = sessionCombo.getValue();
        if (session == null || student == null) {
            return;
        }
        try {
            // If attendance already exists, show it so the lecturer can update it.
            Attendance attendance = attendanceService.findAttendance(session.getSessionId(), student.getStudentId());
            if (attendance != null) {
                statusCombo.setValue(attendance.getStatus());
                remarksField.setText(attendance.getRemarks());
            } else {
                statusCombo.setValue("PRESENT");
                remarksField.clear();
            }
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
