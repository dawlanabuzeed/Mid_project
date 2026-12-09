package server.boundary;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** Server screen: connected clients + live concurrency/audit log. */
public class ServerMonitorUI {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final TableView<ClientRow> tblClients = new TableView<>();
    private final ListView<String> lstLog = new ListView<>();
    private final Map<String, ClientRow> rows = new HashMap<>();   // clientId -> its row in the table

    public void show(Stage stage) {
        tblClients.getColumns().add(column("Client", "clientId"));
        tblClients.getColumns().add(column("IP", "ip"));
        tblClients.getColumns().add(column("Host Name", "host"));
        tblClients.getColumns().add(column("Status", "status"));

        VBox root = new VBox(10, tblClients, lstLog);
        stage.setTitle("CrisisSync Server Monitor");
        stage.setScene(new Scene(root, 700, 500));
        stage.show();
    }

    private TableColumn<ClientRow, String> column(String title, String property) {
        TableColumn<ClientRow, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));   // calls getClientId(), getIp(), ...
        return col;
    }

    /** Called from the OCSF thread, so every UI change goes through Platform.runLater. */
    public void updateClientStatus(String clientId, String ip, String host, boolean connected) {
        String status = connected ? "CONNECTED" : "DISCONNECTED";
        Platform.runLater(() -> {
            ClientRow row = rows.get(clientId);
            if (row == null) {                       // first time we see this client: add a new row
                row = new ClientRow(clientId, ip, host);
                rows.put(clientId, row);
                tblClients.getItems().add(row);
            }
            row.setStatus(status);
            tblClients.refresh();                    // redraw, so the new status shows at once
            lstLog.getItems().add(now() + "  " + clientId + " (" + ip + ") " + status);
        });
    }

    public void appendLog(String line) {
        Platform.runLater(() -> lstLog.getItems().add(now() + "  " + line));
    }

    private String now() {
        return LocalTime.now().format(TIME);
    }

    /** One row of the clients table. Public getters are needed by PropertyValueFactory. */
    public static class ClientRow {
        private final String clientId;
        private final String ip;
        private final String host;
        private String status;

        public ClientRow(String clientId, String ip, String host) {
            this.clientId = clientId;
            this.ip = ip;
            this.host = host;
        }

        public String getClientId() { return clientId; }
        public String getIp() { return ip; }
        public String getHost() { return host; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
