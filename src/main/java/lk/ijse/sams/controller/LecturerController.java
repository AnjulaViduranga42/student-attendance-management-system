package lk.ijse.sams.controller;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lk.ijse.sams.entity.Lecturer;
import lk.ijse.sams.entity.Subject;
import lk.ijse.sams.service.CourseService;
import lk.ijse.sams.service.LecturerService;
import lk.ijse.sams.util.AlertUtil;

import java.util.List;

// Controller for lecturer CRUD and subject assignment management.
public class LecturerController {
    private final LecturerService lecturerService = new LecturerService();
    private final CourseService courseService = new CourseService();
    private final TableView<Lecturer> table = new TableView<>();
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final ListView<Subject> subjectList = new ListView<>();

    public Parent getView() {
        // Multiple selection allows one lecturer to teach several subjects.
        table.getColumns().setAll(column("ID", "lecturerId"), column("Name", "fullName"),
                column("Email", "email"), column("Phone", "phone"));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, lecturer) -> fillForm(lecturer));
        subjectList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        subjectList.setPrefHeight(140);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Username"), usernameField);
        form.addRow(1, new Label("Password"), passwordField);
        form.addRow(2, new Label("Name"), nameField);
        form.addRow(3, new Label("Email"), emailField);
        form.addRow(4, new Label("Phone"), phoneField);
        form.addRow(5, new Label("Subjects"), subjectList);

        Button save = new Button("Save");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        save.setOnAction(event -> save());
        update.setOnAction(event -> update());
        delete.setOnAction(event -> delete());

        VBox root = new VBox(12, new Label("Lecturer Management"), form, new HBox(8, save, update, delete), table);
        root.setPadding(new Insets(18));
        loadData();
        return root;
    }

    private void save() {
        try {
            // Saving a lecturer creates both the lecturer profile and the lecturer login account.
            lecturerService.saveLecturer(usernameField.getText(), passwordField.getText(),
                    new Lecturer(0, 0, nameField.getText(), emailField.getText(), phoneField.getText()), selectedSubjectIds());
            loadData();
            clear();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void update() {
        Lecturer selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a lecturer first.");
            return;
        }
        try {
            selected.setFullName(nameField.getText());
            selected.setEmail(emailField.getText());
            selected.setPhone(phoneField.getText());
            lecturerService.updateLecturer(selected, selectedSubjectIds());
            loadData();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void delete() {
        Lecturer selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Select a lecturer first.");
            return;
        }
        try {
            lecturerService.deleteLecturer(selected.getLecturerId());
            loadData();
            clear();
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void fillForm(Lecturer lecturer) {
        if (lecturer == null) {
            return;
        }
        usernameField.clear();
        passwordField.clear();
        nameField.setText(lecturer.getFullName());
        emailField.setText(lecturer.getEmail());
        phoneField.setText(lecturer.getPhone());
        subjectList.getSelectionModel().clearSelection();
        try {
            List<Integer> subjectIds = lecturerService.getSubjectIds(lecturer.getLecturerId());
            for (int i = 0; i < subjectList.getItems().size(); i++) {
                if (subjectIds.contains(subjectList.getItems().get(i).getSubjectId())) {
                    subjectList.getSelectionModel().select(i);
                }
            }
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private List<Integer> selectedSubjectIds() {
        // Store only ids in the relationship table, not display text.
        return subjectList.getSelectionModel().getSelectedItems().stream()
                .map(Subject::getSubjectId)
                .toList();
    }

    private void loadData() {
        try {
            table.setItems(FXCollections.observableArrayList(lecturerService.getAllLecturers()));
            subjectList.setItems(FXCollections.observableArrayList(courseService.getAllSubjects()));
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }

    private void clear() {
        usernameField.clear();
        passwordField.clear();
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        subjectList.getSelectionModel().clearSelection();
    }

    private <T> TableColumn<T, Object> column(String title, String property) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
