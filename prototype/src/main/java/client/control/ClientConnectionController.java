package client.control;

import common.protocol.Message;
import ocsf.client.AbstractClient;

import java.io.IOException;

/** Holds the connection to the server and receives every message from it, including broadcasts. */
public class ClientConnectionController extends AbstractClient {
    private ClientEquipmentController equipmentController;
    private volatile boolean closingOnPurpose = false;   // true when the user pressed Disconnect - no error then

    public ClientConnectionController(String host, int port) {
        super(host, port);
    }

    public void connect() throws IOException {
        openConnection();
    }

    /** Use this instead of closeConnection(), so a planned disconnect is not shown as an error. */
    public void disconnect() throws IOException {
        closingOnPurpose = true;
        closeConnection();
    }

    public void setEquipmentController(ClientEquipmentController equipmentController) {
        this.equipmentController = equipmentController;
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        if (!(msg instanceof Message message)) {
            return;
        }
        // TODO: route by message.getType():
        //   GET_EQUIPMENT, UPDATE_BROADCAST -> equipmentController.onEquipmentUpdated(message)
        //   CONFLICT                        -> equipmentController.onConflict(message)
        //   ERROR                           -> equipmentController.onError(message)
    }

    /** The server closed the connection (for example the server was stopped). */
    @Override
    protected void connectionClosed() {
        if (!closingOnPurpose && equipmentController != null) {
            equipmentController.onConnectionLost("The server closed the connection.");
        }
    }

    /** The connection broke (network down, server crashed). */
    @Override
    protected void connectionException(Exception exception) {
        if (equipmentController != null) {
            equipmentController.onConnectionLost("Connection to the server was lost: " + exception.getMessage());
        }
    }
}
