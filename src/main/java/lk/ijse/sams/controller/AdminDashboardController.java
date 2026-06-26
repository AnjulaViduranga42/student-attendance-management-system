package lk.ijse.sams.controller;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import lk.ijse.sams.util.SceneNavigator;

// Controller for the admin dashboard and module navigation.
public class AdminDashboardController {
    private final BorderPane root = new BorderPane();

    public Parent getView() {
        // Admin users can access all coursework modules.
        Label title = new Label("Admin Dashboard");
        title.getStyleClass().add("title");

        Button courses = menuButton("Courses & Subjects");
        Button students = menuButton("Students");
        Button lecturers = menuButton("Lecturers");
        Button schedules = menuButton("Class Scheduling");
        Button reports = menuButton("Attendance Reports");
        Button logout = menuButton("Logout");

        courses.setOnAction(event -> root.setCenter(new CourseController().getView()));
        students.setOnAction(event -> root.setCenter(new StudentController().getView()));
        lecturers.setOnAction(event -> root.setCenter(new LecturerController().getView()));
        schedules.setOnAction(event -> root.setCenter(new ScheduleController(false).getView()));
        reports.setOnAction(event -> root.setCenter(new ReportController().getView()));
        logout.setOnAction(event -> SceneNavigator.showLogin());

        VBox menu = new VBox(10, title, courses, students, lecturers, schedules, reports, logout);
        menu.setPadding(new Insets(18));
        menu.getStyleClass().add("sidebar");
        root.setLeft(menu);
        root.setCenter(new CourseController().getView());
        return root;
    }

    private Button menuButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
