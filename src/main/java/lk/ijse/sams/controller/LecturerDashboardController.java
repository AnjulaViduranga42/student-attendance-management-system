package lk.ijse.sams.controller;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import lk.ijse.sams.util.SceneNavigator;

// Controller for the lecturer dashboard and restricted lecturer modules.
public class LecturerDashboardController {
    private final BorderPane root = new BorderPane();

    public Parent getView() {
        // Lecturer users only receive class schedule and attendance features.
        Label title = new Label("Lecturer Dashboard");
        title.getStyleClass().add("title");

        Button schedules = menuButton("My Classes");
        Button attendance = menuButton("Mark Attendance");
        Button logout = menuButton("Logout");

        schedules.setOnAction(event -> root.setCenter(new ScheduleController(true).getView()));
        attendance.setOnAction(event -> root.setCenter(new AttendanceController().getView()));
        logout.setOnAction(event -> SceneNavigator.showLogin());

        VBox menu = new VBox(10, title, schedules, attendance, logout);
        menu.setPadding(new Insets(18));
        menu.getStyleClass().add("sidebar");
        root.setLeft(menu);
        root.setCenter(new AttendanceController().getView());
        return root;
    }

    private Button menuButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }
}
