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
import lk.ijse.sams.entity.Subject;
import lk.ijse.sams.service.CourseService;
import lk.ijse.sams.util.AlertUtil;

// Controller for course CRUD and subject CRUD.
public class CourseController {
    private final CourseService service = new CourseService();
    private final TableView<Course> courseTable = new TableView<>();
    private final TableView<Subject> subjectTable = new TableView<>();
    private final TextField courseCodeField = new TextField();
    private final TextField courseNameField = new TextField();
    private final TextField descriptionField = new TextField();
    private final ComboBox<Course> courseCombo = new ComboBox<>();
    private final TextField subjectCodeField = new TextField();
    private final TextField subjectNameField = new TextField();

    public Parent getView() {
        // One screen handles both course records and their related subjects.
        configureTables();
        Button saveCourse = new Button("Save Course");
        Button updateCourse = new Button("Update Course");
        Button deleteCourse = new Button("Delete Course");
        Button saveSubject = new Button("Save Subject");
        Button updateSubject = new Button("Update Subject");
        Button deleteSubject = new Button("Delete Subject");

        saveCourse.setOnAction(event -> saveCourse());
        updateCourse.setOnAction(event -> updateCourse());
        deleteCourse.setOnAction(event -> deleteCourse());
        saveSubject.setOnAction(event -> saveSubject());
        updateSubject.setOnAction(event -> updateSubject());
        deleteSubject.setOnAction(event -> deleteSubject());

        GridPane courseForm = grid();
        courseForm.addRow(0, new Label("Code"), courseCodeField);
        courseForm.addRow(1, new Label("Name"), courseNameField);
        courseForm.addRow(2, new Label("Description"), descriptionField);

        GridPane subjectForm = grid();
        subjectForm.addRow(0, new Label("Course"), courseCombo);
        subjectForm.addRow(1, new Label("Subject Code"), subjectCodeField);
        subjectForm.addRow(2, new Label("Subject Name"), subjectNameField);

        VBox courses = new VBox(10, new Label("Course Management"), courseForm,
                new HBox(8, saveCourse, updateCourse, deleteCourse), courseTable);
        VBox subjects = new VBox(10, new Label("Subject Management"), subjectForm,
                new HBox(8, saveSubject, updateSubject, deleteSubject), subjectTable);
        HBox root = new HBox(18, courses, subjects);
        root.setPadding(new Insets(18));
        loadData();
        return root;
    }

    private void configureTables() {
        // PropertyValueFactory reads values from entity getter methods.
        courseTable.getColumns().setAll(column("ID", "courseId"), column("Code", "courseCode"), column("Name", "courseName"));
        subjectTable.getColumns().setAll(column("ID", "subjectId"), column("Code", "subjectCode"), column("Name", "subjectName"));
        courseTable.setPrefWidth(500);
        subjectTable.setPrefWidth(500);
        // When a row is selected, copy its values into the form for update/delete actions.
        courseTable.getSelectionModel().selectedItemProperty().addListener((obs, old, course) -> {
            if (course != null) {
                courseCodeField.setText(course.getCourseCode());
                courseNameField.setText(course.getCourseName());
                descriptionField.setText(course.getDescription());
                courseCombo.setValue(course);
            }
        });
        subjectTable.getSelectionModel().selectedItemProperty().addListener((obs, old, subject) -> {
            if (subject != null) {
                subjectCodeField.setText(subject.getSubjectCode());
                subjectNameField.setText(subject.getSubjectName());
                courseCombo.getItems().stream()
                        .filter(course -> course.getCourseId() == subject.getCourseId())
                        .findFirst()
                        .ifPresent(courseCombo::setValue);
            }
        });
    }

    private void saveCourse() {
        try {
            service.saveCourse(new Course(0, courseCodeField.getText(), courseNameField.getText(), descriptionField.getText()));
            loadData();
            clearCourseForm();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void updateCourse() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a course first.");
            return;
        }
        try {
            selected.setCourseCode(courseCodeField.getText());
            selected.setCourseName(courseNameField.getText());
            selected.setDescription(descriptionField.getText());
            service.updateCourse(selected);
            loadData();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void deleteCourse() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a course first.");
            return;
        }
        try {
            service.deleteCourse(selected.getCourseId());
            loadData();
            clearCourseForm();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void saveSubject() {
        Course course = courseCombo.getValue();
        try {
            service.saveSubject(new Subject(0, course == null ? 0 : course.getCourseId(), subjectCodeField.getText(), subjectNameField.getText()));
            loadData();
            clearSubjectForm();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void updateSubject() {
        Subject selected = subjectTable.getSelectionModel().getSelectedItem();
        Course course = courseCombo.getValue();
        if (selected == null) {
            AlertUtil.showError("Select a subject first.");
            return;
        }
        try {
            selected.setCourseId(course == null ? 0 : course.getCourseId());
            selected.setSubjectCode(subjectCodeField.getText());
            selected.setSubjectName(subjectNameField.getText());
            service.updateSubject(selected);
            loadData();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void deleteSubject() {
        Subject selected = subjectTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a subject first.");
            return;
        }
        try {
            service.deleteSubject(selected.getSubjectId());
            loadData();
            clearSubjectForm();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void loadData() {
        try {
            // Reload tables and ComboBox values after every save/update/delete.
            courseTable.setItems(FXCollections.observableArrayList(service.getAllCourses()));
            subjectTable.setItems(FXCollections.observableArrayList(service.getAllSubjects()));
            courseCombo.setItems(FXCollections.observableArrayList(service.getAllCourses()));
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void clearCourseForm() {
        courseCodeField.clear();
        courseNameField.clear();
        descriptionField.clear();
    }

    private void clearSubjectForm() {
        subjectCodeField.clear();
        subjectNameField.clear();
    }

    private GridPane grid() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        return grid;
    }

    private <T> TableColumn<T, Object> column(String title, String property) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
