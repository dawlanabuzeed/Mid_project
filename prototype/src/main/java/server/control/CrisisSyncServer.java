package server.control;

import common.entity.Equipment;
import common.protocol.MessageType;
import common.protocol.Message;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;
import server.boundary.ServerMonitorUI;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import common.entity.ResourceStatus;

/** Receives every message and routes it to the right controller. No business logic here. */
public class CrisisSyncServer extends AbstractServer {
    private final EquipmentController equipmentController;
    private final ServerMonitorUI monitor;
    private final AtomicInteger nextClientId = new AtomicInteger(1);   // safe when two clients connect at once

    public CrisisSyncServer(int port, EquipmentController equipmentController, ServerMonitorUI monitor) {
        super(port);
        this.equipmentController = equipmentController;
        this.monitor = monitor;
    }

    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (!(msg instanceof Message message)) {
            sendError(client, null, "Unknown message format");
            return;
        }
        try {
            switch (message.getType()) {
                case GET_EQUIPMENT -> {
                    List<Equipment> list = equipmentController.getAllEquipment(clientId(client));
                    client.sendToClient(new Message(MessageType.GET_EQUIPMENT, list, message.getRequestId()));
                }
                case UPDATE_EQUIPMENT -> {
                    // 1. unpack the request: payload = Object[] { equipmentId, status, stationId }
                    Object[] p = (Object[]) message.getPayload();
                    int equipmentId = (Integer) p[0];
                    ResourceStatus status = (ResourceStatus) p[1];
                    int stationId = (Integer) p[2];

                    // 2. try to save (pessimistic lock: SELECT ... FOR UPDATE in a transaction)
                    boolean saved = equipmentController.updateEquipment(
                            equipmentId, status, stationId, clientId(client));

                    // 3. read the table again - this is what everyone must see now
                    List<Equipment> fresh = equipmentController.getAllEquipment(clientId(client));

                    if (saved) {
                        // won the lock -> every client refreshes automatically
                        sendToAllClients(new Message(MessageType.UPDATE_BROADCAST, fresh, message.getRequestId()));
                    } else {
                        // lost -> only this client hears about the conflict, then gets the real data
                        client.sendToClient(new Message(MessageType.CONFLICT,
                                "Equipment " + equipmentId + " was already changed by another client",
                                message.getRequestId()));
                        client.sendToClient(new Message(MessageType.GET_EQUIPMENT, fresh, message.getRequestId()));
                    }
                }
                default -> sendError(client, message.getRequestId(), "Unknown request: " + message.getType());
            }
        } catch (SQLException e) {
            // MySQL stopped, connection lost, bad data in a row
            monitor.appendLog("DB ERROR (" + clientId(client) + "): " + e.getMessage());
            sendError(client, message.getRequestId(), "Database error - please try again");
        } catch (IllegalArgumentException | ClassCastException | ArrayIndexOutOfBoundsException | NullPointerException e) {
            // wrong input (validation in a controller) or a payload in the wrong shape
            monitor.appendLog("BAD REQUEST (" + clientId(client) + "): " + e.getMessage());
            sendError(client, message.getRequestId(), "Invalid request: " + e.getMessage());
        } catch (IOException e) {
            // the answer could not be sent - the client is already gone
            monitor.appendLog("Could not answer " + clientId(client) + " - connection lost");
        }
    }

    /** Sends an ERROR message; if even that fails the client is gone, so only log it. */
    private void sendError(ConnectionToClient client, String requestId, String text) {
        try {
            client.sendToClient(new Message(MessageType.ERROR, text, requestId));
        } catch (IOException e) {
            monitor.appendLog("Could not send error to " + clientId(client) + " - connection lost");
        }
    }

    private String clientId(ConnectionToClient client) {
        Object id = client.getInfo("clientId");
        return id == null ? "unknown client" : id.toString();
    }

    @Override
    protected void clientConnected(ConnectionToClient client) {
        String id = "Client-" + nextClientId.getAndIncrement();
        String ip = client.getInetAddress().getHostAddress();
        String host = client.getInetAddress().getHostName();

        // Save them on the connection now: after a disconnect the socket is closed and getInetAddress() no longer works
        client.setInfo("clientId", id);
        client.setInfo("ip", ip);
        client.setInfo("host", host);

        monitor.updateClientStatus(id, ip, host, true);
    }

    /** Client closed the connection normally. */
    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        markDisconnected(client);
    }

    /** Client vanished without closing (window killed, network cable, crash). */
    @Override
    protected synchronized void clientException(ConnectionToClient client, Throwable exception) {
        markDisconnected(client);
    }

    /** The server itself stopped accepting new clients. */
    @Override
    protected void listeningException(Throwable exception) {
        monitor.appendLog("ERROR: server stopped accepting clients - " + exception.getMessage());
    }

    private void markDisconnected(ConnectionToClient client) {
        monitor.updateClientStatus(
                (String) client.getInfo("clientId"),
                (String) client.getInfo("ip"),
                (String) client.getInfo("host"),
                false);
    }
}
