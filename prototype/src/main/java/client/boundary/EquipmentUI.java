package client.boundary;

import client.control.ClientEquipmentController;
import common.entity.Equipment;
import common.entity.enums.ResourceStatus;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/** Equipment table with live updates + update form. */
public class EquipmentUI {
    private final TableView<Equipment> tblEquipment = new TableView<>();
    private final ComboBox<ResourceStatus> cmbStatus = new ComboBox<>();
    private final TextField txtStationId = new TextField();
    private final Stage stage;
    private final ClientEquipmentController controller;

    public EquipmentUI(Stage stage, ClientEquipmentController controller) {
        this.stage = stage;
        this.controller = controller;
        controller.setUi(this);
    }

    public void show() {
        // TODO: add table columns: id, type, status, station, engine hours, last update, version
        TableColumn<Equipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getResourceId()));


        cmbStatus.getItems().addAll(ResourceStatus.Available, ResourceStatus.Reserved, ResourceStatus.OutOfService);
        txtStationId.setPromptText("Station ID");
        Button btnUpdate = new Button("Update");
        btnUpdate.setOnAction(e -> onUpdateClicked());

        VBox root = new VBox(10, tblEquipment, new HBox(8, cmbStatus, txtStationId, btnUpdate));
        stage.setTitle("CrisisSync - Equipment");
        stage.setScene(new Scene(root, 800, 500));
        stage.show();
        // TODO: ask the server for the data: controller.loadEquipment()
    }

    public void onUpdateClicked() {
        // TODO: take the selected row, the status and the station id and call
        //       controller.updateEquipment(id, status, stationId, selected.getVersion())
        //  Check BEFORE sending (each one -> showError(...) and return):
        //   - no row selected            - no status chosen
        //   - station ID empty / not a number (Integer.parseInt throws NumberFormatException) / not > 0
        //  updateEquipment throws IOException when the connection is gone -> showError(...)
    }

    /** May be called from the OCSF thread, so it goes through Platform.runLater. */
    public void refreshTable(List<Equipment> items) {
        Platform.runLater(() -> tblEquipment.getItems().setAll(items));
    }

    public void showSuccess(String text) {
        Platform.runLater(() -> {
            // TODO: green confirmation message
        });
    }

    public void showError(String text) {
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, text).showAndWait());
    }

    public void showConnectionLost(String reason) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR, reason + "\nPlease connect again.");
            alert.setHeaderText("Disconnected from the server");
            alert.showAndWait();
        });
    }

    public void showConflictAlert(String text) {
        Platform.runLater(() -> {
            // TODO: Alert that clearly says the item was taken by another client
        });
    }
}
