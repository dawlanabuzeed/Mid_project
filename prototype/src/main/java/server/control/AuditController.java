package server.control;

import server.boundary.ServerMonitorUI;

/** Writes every request and its result to the server log, for all controllers. */
public class AuditController {
    private final ServerMonitorUI monitor;

    public AuditController(ServerMonitorUI monitor) {
        this.monitor = monitor;
    }

    /**
     * One line in the server log. The time is added by ServerMonitorUI.appendLog.
     * oldStatus / newStatus may be null for actions that change nothing (a SELECT).
     */
    public void logChange(String clientId, String action, String oldStatus, String newStatus) {
        StringBuilder line = new StringBuilder();
        line.append(clientId == null ? "server" : clientId).append(": ").append(action);
        if (oldStatus != null || newStatus != null) {
            line.append(" [").append(oldStatus).append(" -> ").append(newStatus).append("]");
        }
        monitor.appendLog(line.toString());
    }
}
