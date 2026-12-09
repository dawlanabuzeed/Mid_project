package common.entity;

import common.entity.enums.EquipmentType;
import common.entity.enums.ResourceStatus;

import java.time.LocalDateTime;

/** One row of the Equipment table. */
public class Equipment extends Resource {
    private EquipmentType equipmentType;
    private int engineHours;
    private LocalDateTime lastStatusUpdate;

    public Equipment(int equipmentId, EquipmentType equipmentType, ResourceStatus status,
                     int currentStationId, int engineHours, LocalDateTime lastStatusUpdate, int version) {
        super(equipmentId, status, currentStationId, version);
        this.equipmentType = equipmentType;
        this.engineHours = engineHours;
        this.lastStatusUpdate = lastStatusUpdate;
    }

    public EquipmentType getEquipmentType() { return equipmentType; }
    public int getEngineHours() { return engineHours; }
    public LocalDateTime getLastStatusUpdate() { return lastStatusUpdate; }
}
