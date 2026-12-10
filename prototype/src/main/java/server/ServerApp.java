package server;

import javafx.application.Application;
import javafx.stage.Stage;
import server.boundary.ServerMonitorUI;
import server.control.AuditController;
import server.control.CrisisSyncServer;
import server.control.EquipmentController;
import server.dao.DBConnection;
import server.dao.EquipmentDAO;

import java.io.IOException;
import java.net.BindException;
import java.sql.SQLException;

/** Entry point of G10_Prototype_Server.jar */
public class ServerApp extends Application {
    private static final int DEFAULT_PORT = 5555;
    private CrisisSyncServer server;

    @Override
    public void start(Stage stage) {
        ServerMonitorUI monitor = new ServerMonitorUI();
        monitor.show(stage);   // show the window first, so every startup error is visible in the log

        // 1. MySQL: missing db.properties, MySQL not running, wrong password, schema missing
        DBConnection db;
        try {
            db = new DBConnection();
            db.testConnection();
            monitor.appendLog("Connected to MySQL");
        } catch (IllegalStateException | SQLException e) {
            monitor.appendLog("ERROR: cannot connect to MySQL - " + e.getMessage());
            monitor.appendLog("Check that MySQL is running and db.properties is correct, then restart the server.");
            return;
        }

        AuditController audit = new AuditController(monitor);
        EquipmentController equipmentController = new EquipmentController(db, new EquipmentDAO(db), audit);
        server = new CrisisSyncServer(DEFAULT_PORT, equipmentController, monitor);

        // 2. Port: already taken by another program / a server that is already running
        try {
            server.listen();
            monitor.appendLog("Server listening on port " + DEFAULT_PORT);
        } catch (BindException e) {
            monitor.appendLog("ERROR: port " + DEFAULT_PORT + " is already in use - is another server already running?");
        } catch (IOException e) {
            monitor.appendLog("ERROR: cannot start listening - " + e.getMessage());
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            try {
                server.close();
            } catch (IOException ignored) {
                // the program is closing anyway
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
