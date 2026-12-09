package server.control;

import server.boundary.ServerMonitorUI;

/** Writes every request and its result to the server log, for all controllers. */
public class AuditController {
    private final ServerMonitorUI monitor;

    public AuditController(ServerMonitorUI monitor) {
        this.monitor = monitor;
    }

    public void logChange(String clientId, String action, String oldStatus, String newStatus) {
        // TODO: build one line with the time, the client, the action and old -> new status
        //       and pass it to monitor.appendLog(...)
    }
}
