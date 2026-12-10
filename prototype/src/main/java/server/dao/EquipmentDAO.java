package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentType;
import common.entity.ResourceStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL on the Equipment table. Use PreparedStatement only. */
public class EquipmentDAO {
    private static final String COLUMNS =
            "equipment_id, equipment_type, status, current_station_id, engine_hours, last_status_update";

    private final DBConnection db;

    public EquipmentDAO(DBConnection db) {
        this.db = db;
    }

    public List<Equipment> findAll() throws SQLException {
        List<Equipment> items = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM Equipment ORDER BY equipment_id";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(toEquipment(rs));
            }
        }
        return items;
    }

    /**
     * Pessimistic locking (Assignment 2, Part B, option B).
     * Locks the row until the transaction on this connection ends (commit / rollback).
     * A second client that asks for the same row WAITS here until the first one finishes.
     * Must be called with auto-commit OFF, otherwise the lock is released at once.
     * @return the item as it is now in the DB, or null if no such item
     */
    public Equipment lockForUpdate(Connection conn, int equipmentId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM Equipment WHERE equipment_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? toEquipment(rs) : null;
            }
        }
    }

    /** Runs inside the same transaction as lockForUpdate (same connection). @return rows changed */
    public int updateStatus(Connection conn, int equipmentId, ResourceStatus status, int stationId) throws SQLException {
        String sql = "UPDATE Equipment SET status = ?, current_station_id = ?, last_status_update = NOW() "
                   + "WHERE equipment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, stationId);
            ps.setInt(3, equipmentId);
            return ps.executeUpdate();
        }
    }

    /** One row -> one Equipment. Bad data in the DB (unknown type/status, empty date) becomes a clear SQLException. */
    private Equipment toEquipment(ResultSet rs) throws SQLException {
        int id = rs.getInt("equipment_id");
        try {
            return new Equipment(
                    id,
                    EquipmentType.valueOf(rs.getString("equipment_type")),
                    ResourceStatus.valueOf(rs.getString("status")),
                    rs.getInt("current_station_id"),
                    rs.getInt("engine_hours"),
                    rs.getTimestamp("last_status_update").toLocalDateTime());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new SQLException("Bad data in Equipment row " + id + ": " + e.getMessage(), e);
        }
    }
}
