package lk.ijse.sams.controller;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lk.ijse.sams.entity.ClassSession;
import lk.ijse.sams.entity.Course;
import lk.ijse.sams.entity.Lecturer;
import lk.ijse.sams.entity.Subject;
import lk.ijse.sams.service.CourseService;
import lk.ijse.sams.service.LecturerService;
import lk.ijse.sams.service.ScheduleService;
import lk.ijse.sams.util.AlertUtil;
import lk.ijse.sams.util.SceneNavigator;

import java.time.LocalTime;

// Controller for class scheduling. It can run in admin-edit mode or lecturer-read-only mode.
public class ScheduleController {
    private final boolean lecturerOnly;
    private final ScheduleService scheduleService = new ScheduleService();
    private final CourseService courseService = new CourseService();
    private final LecturerService lecturerService = new LecturerService();
    private final TableView<ClassSession> table = new TableView<>();
    private final ComboBox<Course> courseCombo = new ComboBox<>();
    private final ComboBox<Subject> subjectCombo = new ComboBox<>();
    private final ComboBox<Lecturer> lecturerCombo = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final TextField startTimeField = new TextField("09:00");
    private final TextField endTimeField = new TextField("11:00");
    private final TextField locationField = new TextField();

    public ScheduleController(boolean lecturerOnly) {
        this.lecturerOnly = lecturerOnly;
    }

    public Parent getView() {
        // The same schedule view is reused for admins and lecturers with different permissions.
        table.getColumns().setAll(column("ID", "sessionId"), column("Course ID", "courseId"),
                column("Subject ID", "subjectId"), column("Date", "classDate"), column("Start", "startTime"),
                column("End", "endTime"), column("Location", "location"));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, session) -> fillForm(session));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Course"), courseCombo);
        form.addRow(1, new Label("Subject"), subjectCombo);
        form.addRow(2, new Label("Lecturer"), lecturerCombo);
        form.addRow(3, new Label("Date"), datePicker);
        form.addRow(4, new Label("Start HH:mm"), startTimeField);
        form.addRow(5, new Label("End HH:mm"), endTimeField);
        form.addRow(6, new Label("Location"), locationField);
        // Lecturers may view their classes, but scheduling changes remain admin-only.
        form.setDisable(lecturerOnly);

        Button save = new Button("Save");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        save.setOnAction(event -> save());
        update.setOnAction(event -> update());
        delete.setOnAction(event -> delete());
        HBox actions = new HBox(8, save, update, delete);
        actions.setDisable(lecturerOnly);

        VBox root = new VBox(12, new Label(lecturerOnly ? "My Class Schedule" : "Class Scheduling"),
                form, actions, table);
        root.setPadding(new Insets(18));
        loadData();
        return root;
    }

    private void save() {
        try {
            scheduleService.saveSession(readSession(0));
            loadData();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void update() {
        ClassSession selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a class session first.");
            return;
        }
        try {
            scheduleService.updateSession(readSession(selected.getSessionId()));
            loadData();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void delete() {
        ClassSession selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a class session first.");
            return;
        }
        try {
            scheduleService.deleteSession(selected.getSessionId());
            loadData();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private ClassSession readSession(int id) {
        // Parse HH:mm values into LocalTime before the DAO converts them to SQL TIME values.
        Course course = courseCombo.getValue();
        Subject subject = subjectCombo.getValue();
        Lecturer lecturer = lecturerCombo.getValue();
        return new ClassSession(id, course == null ? 0 : course.getCourseId(), subject == null ? 0 : subject.getSubjectId(),
                lecturer == null ? 0 : lecturer.getLecturerId(), datePicker.getValue(),
                LocalTime.parse(startTimeField.getText()), LocalTime.parse(endTimeField.getText()), locationField.getText());
    }

    private void fillForm(ClassSession session) {
        if (session == null) {
            return;
        }
        courseCombo.getItems().stream().filter(course -> course.getCourseId() == session.getCourseId()).findFirst().ifPresent(courseCombo::setValue);
        subjectCombo.getItems().stream().filter(subject -> subject.getSubjectId() == session.getSubjectId()).findFirst().ifPresent(subjectCombo::setValue);
        lecturerCombo.getItems().stream().filter(lecturer -> lecturer.getLecturerId() == session.getLecturerId()).findFirst().ifPresent(lecturerCombo::setValue);
        datePicker.setValue(session.getClassDate());
        startTimeField.setText(session.getStartTime().toString());
        endTimeField.setText(session.getEndTime().toString());
        locationField.setText(session.getLocation());
    }

    private void loadData() {
        try {
            courseCombo.setItems(FXCollections.observableArrayList(courseService.getAllCourses()));
            subjectCombo.setItems(FXCollections.observableArrayList(courseService.getAllSubjects()));
            lecturerCombo.setItems(FXCollections.observableArrayList(lecturerService.getAllLecturers()));
            if (lecturerOnly) {
                // Logged-in lecturer only sees sessions assigned to their lecturer profile.
                Lecturer lecturer = lecturerService.getByUserId(SceneNavigator.getLoggedUser().getUserId());
                table.setItems(FXCollections.observableArrayList(scheduleService.getSessionsByLecturer(lecturer.getLecturerId())));
            } else {
                table.setItems(FXCollections.observableArrayList(scheduleService.getAllSessions()));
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
