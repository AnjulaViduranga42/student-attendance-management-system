package lk.ijse.sams;

import javafx.application.Application;
import javafx.stage.Stage;
import lk.ijse.sams.util.SceneNavigator;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        SceneNavigator.init(stage);
        SceneNavigator.showLogin();
    }

    public static void main(String[] args) {
        launch();
    }
}
