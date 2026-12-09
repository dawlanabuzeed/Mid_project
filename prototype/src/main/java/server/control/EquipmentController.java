package server.control;

import common.entity.Equipment;
import common.entity.enums.ResourceStatus;
import server.dao.EquipmentDAO;

import java.sql.SQLException;
import java.util.List;

/** UC-10 / UC-11 in the prototype: read and update equipment. */
public class EquipmentController {
    private final EquipmentDAO equipmentDAO;
    private final AuditController audit;

    public EquipmentController(EquipmentDAO equipmentDAO, AuditController audit) {
        this.equipmentDAO = equipmentDAO;
        this.audit = audit;
    }

    public List<Equipment> getAllEquipment() throws SQLException {
        // TODO: log the SELECT with audit, then return the DAO result
        return equipmentDAO.findAll();
    }

    /** @return true if the update was saved, false on conflict (Race Condition lost) */
    public boolean updateEquipment(int equipmentId, ResourceStatus status, int stationId, int version, String clientId)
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
        // TODO:
        //  1. call equipmentDAO.updateIfVersionMatches(...)
        //  2. 1 row  -> audit: this client WON the lock, return true
        //  3. 0 rows -> audit: this client was BLOCKED (conflict), return false
        return false;
    }
}
