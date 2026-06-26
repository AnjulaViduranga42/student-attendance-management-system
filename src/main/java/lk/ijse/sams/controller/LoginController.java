package lk.ijse.sams.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import lk.ijse.sams.entity.User;
import lk.ijse.sams.service.AuthService;
import lk.ijse.sams.util.AlertUtil;
import lk.ijse.sams.util.SceneNavigator;

// Controller for the login screen.
public class LoginController {
    private final AuthService authService = new AuthService();
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();

    public Parent getView() {
        // Build a simple JavaFX form programmatically to keep the starter project easy to follow.
        Label title = new Label("Student Attendance Management System");
        title.getStyleClass().add("title");

        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> login());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.add(new Label("Username"), 0, 0);
        form.add(usernameField, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(passwordField, 1, 1);
        form.add(loginButton, 1, 2);

        VBox root = new VBox(22, title, form);
        root.setPadding(new Insets(32));
        root.setAlignment(Pos.CENTER);
        return root;
    }

    private void login() {
        try {
            User user = authService.login(usernameField.getText(), passwordField.getText());
            // Navigation utility decides which dashboard to open based on the user's role.
            SceneNavigator.showDashboard(user);
        } catch (Exception e) {
            AlertUtil.showError(e.getMessage());
        }
    }
}
