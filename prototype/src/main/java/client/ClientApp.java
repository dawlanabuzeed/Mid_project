package client;

import client.boundary.LoginUI;
import javafx.application.Application;
import javafx.stage.Stage;

/** Entry point of G10_Prototype_Client.jar */
public class ClientApp extends Application {
    @Override
    public void start(Stage stage) {
        new LoginUI(stage).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
