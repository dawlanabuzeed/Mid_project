package client.boundary;

import client.control.ClientConnectionController;
import client.control.ClientEquipmentController;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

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
        String host = txtHost.getText().trim();
        String portText = txtPort.getText().trim();
        if (host.isEmpty()) {
            showError("Please enter the server IP");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            showError("Port must be a number");
            return;
        }
        if (port < 1 || port > 65535) {
            showError("Port must be between 1 and 65535");
            return;
        }

        ClientConnectionController connection = new ClientConnectionController(host, port);
        ClientEquipmentController equipmentController = new ClientEquipmentController(connection);
        connection.setEquipmentController(equipmentController);

        try {
            connection.connect();
        } catch (IOException e) {
            showError("Connection failed: " + e.getMessage());
            return;
        }

        new EquipmentUI(stage, equipmentController).show();
    }

    /** Shows an error popup without the duplicate big "Error" header. */
    private void showError(String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR, text);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
