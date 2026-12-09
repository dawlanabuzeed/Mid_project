package server.dao;

import common.entity.Equipment;
import common.entity.enums.ResourceStatus;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import common.entity.enums.EquipmentType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** All SQL on the Equipment table. Use PreparedStatement only. */
public class EquipmentDAO {
    private final DBConnection db;

    public EquipmentDAO(DBConnection db) {
        this.db = db;
    }

    public List<Equipment> findAll() throws SQLException {
        List<Equipment> items = new ArrayList<>();

            String sql = "SELECT equipment_id, equipment_type, status, current_station_id, "
                    + "engine_hours, last_status_update, version "
                    + "FROM Equipment ORDER BY equipment_id";

            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    items.add(toEquipment(rs));
                }
            }
            return items;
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
                    rs.getTimestamp("last_status_update").toLocalDateTime(),
                    rs.getInt("version"));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new SQLException("Bad data in Equipment row " + id + ": " + e.getMessage(), e);
        }
    }

    /**
     * Optimistic locking (Assignment 2, Part B, option A).
     * @return the number of rows changed: 1 = this client won, 0 = someone else changed the row first (conflict)
     */
    public int updateIfVersionMatches(int equipmentId, ResourceStatus status, int stationId, int version) throws SQLException {
        String sql = "UPDATE Equipment "
                + "SET status = ?, current_station_id = ?, last_status_update = NOW(), version = version + 1 "
                + "WHERE equipment_id = ? AND status = 'Available' AND version = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, stationId);
            ps.setInt(3, equipmentId);
            ps.setInt(4, version);
            return ps.executeUpdate();
        }
    }
}
