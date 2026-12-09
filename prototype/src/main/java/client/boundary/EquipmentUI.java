package client.boundary;

import client.control.ClientEquipmentController;
import common.entity.Equipment;
import common.entity.enums.EquipmentType;
import common.entity.enums.ResourceStatus;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

/** Equipment table with live updates + update form. */
public class EquipmentUI {
    private final TableView<Equipment> tblEquipment = new TableView<>();
    private final ComboBox<ResourceStatus> cmbStatus = new ComboBox<>();
    private final TextField txtStationId = new TextField();
    private final Stage stage;
    private final ClientEquipmentController controller;
    private final Label lblMessage = new Label();

    public EquipmentUI(Stage stage, ClientEquipmentController controller) {
        this.stage = stage;
        this.controller = controller;
        controller.setUi(this);
    }

    public void show() {
        // TODO: add table columns: id, type, status, station, engine hours, last update, version
        TableColumn<Equipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getResourceId()));
        tblEquipment.getColumns().add(colId);

        TableColumn<Equipment, EquipmentType> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getEquipmentType()));
        tblEquipment.getColumns().add(colType);

        TableColumn<Equipment, ResourceStatus> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getStatus()));
        tblEquipment.getColumns().add(colStatus);

        TableColumn<Equipment, Integer> colStation = new TableColumn<>("Station");
        colStation.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getCurrentStationId()));
        tblEquipment.getColumns().add(colStation);

        TableColumn<Equipment, Integer> colEngineHours = new TableColumn<>("Engine Hours");
        colEngineHours.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getEngineHours()));
        tblEquipment.getColumns().add(colEngineHours);

        TableColumn<Equipment, Integer> colVersion = new TableColumn<>("Version");
        colVersion.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getVersion()));
        tblEquipment.getColumns().add(colVersion);

        TableColumn<Equipment, LocalDateTime> colLastUpdate = new TableColumn<>("Last Update");
        colLastUpdate.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getLastStatusUpdate()));
        tblEquipment.getColumns().add(colLastUpdate);

        cmbStatus.getItems().addAll(ResourceStatus.Available, ResourceStatus.Reserved, ResourceStatus.OutOfService);
        txtStationId.setPromptText("Station ID");
        Button btnUpdate = new Button("Update");
        btnUpdate.setOnAction(e -> onUpdateClicked());

        VBox root = new VBox(10, tblEquipment, new HBox(8, cmbStatus, txtStationId, btnUpdate), lblMessage);
        stage.setTitle("CrisisSync - Equipment");
        stage.setScene(new Scene(root, 800, 500));
        stage.show();
        // TODO: ask the server for the data: controller.loadEquipment()
        try {
            controller.loadEquipment();
        } catch (IOException e) {
            showError("Could not load equipment: " + e.getMessage());
        }
    }

    public void onUpdateClicked() {
        // TODO: take the selected row, the status and the station id and call
        //       controller.updateEquipment(id, status, stationId, selected.getVersion())
        //  Check BEFORE sending (each one -> showError(...) and return):
        //   - no row selected            - no status chosen
        //   - station ID empty / not a number (Integer.parseInt throws NumberFormatException) / not > 0
        //  updateEquipment throws IOException when the connection is gone -> showError(...)
        Equipment selected = tblEquipment.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a row to update");
            return;
        }
        ResourceStatus status = cmbStatus.getValue();
        if (status == null) {
            showError("Please select a status");
            return;
        }
        String id = txtStationId.getText();
        if (id == null || id.isEmpty()) {
            showError("Please enter a station ID");
            return;
        }
        try {
            int stationId = Integer.parseInt(id);
            if (stationId <= 0) {
                showError("Station ID must be a positive number");
                return;
            }
            controller.updateEquipment(selected.getResourceId(), status, stationId, selected.getVersion());
        } catch (NumberFormatException e) {
            showError("Station ID must be a number");
        } catch (IOException e) {
            showError("Could not update equipment: " + e.getMessage());
        }
    }

    /** May be called from the OCSF thread, so it goes through Platform.runLater. */
    public void refreshTable(List<Equipment> items) {
        Platform.runLater(() -> tblEquipment.getItems().setAll(items));
    }

    public void showSuccess(String text) {
        Platform.runLater(() -> {
            lblMessage.setText(text);
            lblMessage.setStyle("-fx-text-fill: green;");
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
            Alert alert = new Alert(Alert.AlertType.ERROR, text);
            alert.setHeaderText("Conflict");
            alert.showAndWait();
        });
    }
}
