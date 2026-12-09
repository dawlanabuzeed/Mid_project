package client.control;

import client.boundary.EquipmentUI;
import common.entity.enums.ResourceStatus;
import common.protocol.Message;

import java.io.IOException;

/** Equipment actions on the client: load, update, and react to answers / broadcasts. */
public class ClientEquipmentController {
    private final ClientConnectionController connection;
    private EquipmentUI ui;

    public ClientEquipmentController(ClientConnectionController connection) {
        this.connection = connection;
    }

    public void setUi(EquipmentUI ui) {
        this.ui = ui;
    }

    public void loadEquipment() throws IOException {
        // TODO: connection.sendToServer(new Message(MessageType.GET_EQUIPMENT, null, <request id>))
    }

    public void updateEquipment(int equipmentId, ResourceStatus status, int stationId, int version) throws IOException {
        // TODO: send UPDATE_EQUIPMENT with payload new Object[] { equipmentId, status, stationId, version }
        //       version = the version the user SAW in the table - this is what makes the optimistic lock work
    }

    public void onEquipmentUpdated(Message msg) {
        // TODO: take the List<Equipment> from msg.getPayload() and call ui.refreshTable(...)
        //       if this was the answer to OUR update, also ui.showSuccess(...)
    }

    public void onConflict(Message msg) {
        // TODO: ui.showConflictAlert(...)
    }

    /** The server answered with ERROR (bad input, DB problem). */
    public void onError(Message msg) {
        if (ui != null) {
            ui.showError(String.valueOf(msg.getPayload()));
        }
    }

    public void onConnectionLost(String reason) {
        if (ui != null) {
            ui.showConnectionLost(reason);
        }
    }
}
