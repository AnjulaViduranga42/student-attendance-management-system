package lk.ijse.sams.util;

import javafx.scene.control.Alert;

public class AlertUtil {
    private AlertUtil() {
    }

    public static void showInfo(String message) {
        show(Alert.AlertType.INFORMATION, "Information", message);
    }

    public static void showError(String message) {
        show(Alert.AlertType.ERROR, "Error", message);
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
