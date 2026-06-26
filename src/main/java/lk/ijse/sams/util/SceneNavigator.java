package lk.ijse.sams.util;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lk.ijse.sams.controller.AdminDashboardController;
import lk.ijse.sams.controller.LecturerDashboardController;
import lk.ijse.sams.controller.LoginController;
import lk.ijse.sams.entity.User;

public class SceneNavigator {
    private static Stage stage;
    private static User loggedUser;

    private SceneNavigator() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static User getLoggedUser() {
        return loggedUser;
    }

    public static void showLogin() {
        // Clear the session when returning to the login screen.
        loggedUser = null;
        setScene(new LoginController().getView(), "SAMS - Login", 420, 320);
    }

    public static void showDashboard(User user) {
        // Role-based routing is handled here so individual controllers stay focused on UI actions.
        loggedUser = user;
        if ("ADMIN".equals(user.getRole())) {
            setScene(new AdminDashboardController().getView(), "SAMS - Admin Dashboard", 1100, 720);
        } else {
            setScene(new LecturerDashboardController().getView(), "SAMS - Lecturer Dashboard", 1000, 680);
        }
    }

    private static void setScene(Parent root, String title, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(SceneNavigator.class.getResource("/css/style.css").toExternalForm());
        stage.setTitle(title);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
