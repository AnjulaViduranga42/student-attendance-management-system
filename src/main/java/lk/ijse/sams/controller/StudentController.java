package lk.ijse.sams.controller;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lk.ijse.sams.entity.Course;
import lk.ijse.sams.entity.Student;
import lk.ijse.sams.service.CourseService;
import lk.ijse.sams.service.StudentService;
import lk.ijse.sams.util.AlertUtil;

// Controller for student CRUD operations.
public class StudentController {
    private final StudentService studentService = new StudentService();
    private final CourseService courseService = new CourseService();
    private final TableView<Student> table = new TableView<>();
    private final TextField regNoField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final ComboBox<Course> courseCombo = new ComboBox<>();

    public Parent getView() {
        // Table and form are kept on the same screen for quick CRUD workflow.
        table.getColumns().setAll(column("ID", "studentId"), column("Reg No", "registrationNo"),
                column("Name", "fullName"), column("Email", "email"), column("Phone", "phone"));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, student) -> fillForm(student));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Reg No"), regNoField);
        form.addRow(1, new Label("Name"), nameField);
        form.addRow(2, new Label("Email"), emailField);
        form.addRow(3, new Label("Phone"), phoneField);
        form.addRow(4, new Label("Course"), courseCombo);

        Button save = new Button("Save");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        save.setOnAction(event -> save());
        update.setOnAction(event -> update());
        delete.setOnAction(event -> delete());

        VBox root = new VBox(12, new Label("Student Management"), form, new HBox(8, save, update, delete), table);
        root.setPadding(new Insets(18));
        loadData();
        return root;
    }

    private void save() {
        try {
            studentService.saveStudent(readStudent(0));
            loadData();
            clear();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void update() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a student first.");
            return;
        }
        try {
            studentService.updateStudent(readStudent(selected.getStudentId()));
            loadData();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void delete() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a student first.");
            return;
        }
        try {
            studentService.deleteStudent(selected.getStudentId());
            loadData();
            clear();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private Student readStudent(int id) {
        // Convert the current form state into an entity before passing it to the service layer.
        Course course = courseCombo.getValue();
        return new Student(id, regNoField.getText(), nameField.getText(), emailField.getText(),
                phoneField.getText(), course == null ? 0 : course.getCourseId());
    }

    private void fillForm(Student student) {
        if (student == null) {
            return;
        }
        regNoField.setText(student.getRegistrationNo());
        nameField.setText(student.getFullName());
        emailField.setText(student.getEmail());
        phoneField.setText(student.getPhone());
        courseCombo.getItems().stream()
                .filter(course -> course.getCourseId() == student.getCourseId())
                .findFirst()
                .ifPresent(courseCombo::setValue);
    }

    private void loadData() {
        try {
            // Refresh students and courses so new course records are available for enrollment.
            table.setItems(FXCollections.observableArrayList(studentService.getAllStudents()));
            courseCombo.setItems(FXCollections.observableArrayList(courseService.getAllCourses()));
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void clear() {
        regNoField.clear();
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        courseCombo.setValue(null);
    }

    private <T> TableColumn<T, Object> column(String title, String property) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
