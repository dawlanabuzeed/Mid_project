package client.boundary;

import client.control.ClientConnectionController;
import client.control.ClientEquipmentController;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Server IP + Port screen. No localhost in code - the user types the server address. */
public class LoginUI {
    private final TextField txtHost = new TextField();
    private final TextField txtPort = new TextField("5555");
    private final Stage stage;

    public LoginUI(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        txtHost.setPromptText("Server IP, e.g. 192.168.1.20");
        Button btnConnect = new Button("Connect");
        btnConnect.setOnAction(e -> onConnectClicked());
        VBox root = new VBox(8, new Label("Server IP"), txtHost, new Label("Port"), txtPort, btnConnect);
        stage.setTitle("CrisisSync - Connect");
        stage.setScene(new Scene(root, 320, 220));
        stage.show();
    }

    public void onConnectClicked() {
        // TODO:
        //  1. read and validate host and port (port must be a number)
        //  2. connection = new ClientConnectionController(host, port); connection.connect()
        //  3. equipmentController = new ClientEquipmentController(connection);
        //     connection.setEquipmentController(equipmentController)
        //  4. new EquipmentUI(stage, equipmentController).show()
        //  5. on failure show an Alert with the reason
    }
}
