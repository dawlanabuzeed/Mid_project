package server.control;

import common.entity.Equipment;
import common.entity.ResourceStatus;
import server.dao.DBConnection;
import server.dao.EquipmentDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** UC-10 / UC-11 in the prototype: read and update equipment. */
public class EquipmentController {
    private final DBConnection db;
    private final EquipmentDAO equipmentDAO;
    private final AuditController audit;

    public EquipmentController(DBConnection db, EquipmentDAO equipmentDAO, AuditController audit) {
        this.db = db;
        this.equipmentDAO = equipmentDAO;
        this.audit = audit;
    }

    public List<Equipment> getAllEquipment(String clientId) throws SQLException {
        List<Equipment> items = equipmentDAO.findAll();
        audit.logChange(clientId, "READ: SELECT all equipment (" + items.size() + " rows)", null, null);
        return items;
    }

    /**
     * Pessimistic locking in one JDBC transaction: lock the row, check it, update, commit.
     * @return true if the update was saved, false if the item was no longer Available (Race Condition lost)
     */
    public boolean updateEquipment(int equipmentId, ResourceStatus status, int stationId, String clientId)
            throws SQLException {
        // Wrong input -> IllegalArgumentException; CrisisSyncServer sends its message back to the client as ERROR
        if (equipmentId <= 0) {
            throw new IllegalArgumentException("Equipment ID must be a positive number");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status is missing");
        }
        if (status == ResourceStatus.Unavailable) {
            throw new IllegalArgumentException("Unavailable is a staff status, not an equipment status");
        }
        if (stationId <= 0) {
            throw new IllegalArgumentException("Station ID must be a positive number");
        }

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);                       // start the transaction
            try {
                // 1. lock the row - a second client waits here until we commit or roll back
                Equipment current = equipmentDAO.lockForUpdate(conn, equipmentId);
                if (current == null) {
                    throw new IllegalArgumentException("Equipment " + equipmentId + " does not exist");
                }

                // 2. someone else already took it -> undo and report a conflict
                if (!current.isAvailable()) {
                    conn.rollback();
                    audit.logChange(clientId, "BLOCKED: equipment " + equipmentId + " is already taken",
                            current.getStatus().name(), status.name());
                    return false;
                }

                // 3. it is ours -> update and commit (this also releases the lock)
                equipmentDAO.updateStatus(conn, equipmentId, status, stationId);
                conn.commit();
                audit.logChange(clientId, "WON the lock: UPDATE equipment " + equipmentId
                        + " to station " + stationId, current.getStatus().name(), status.name());
                return true;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();                             // never leave a half transaction or a held lock
                throw e;
            }
        }
    }
}
