package common.entity;

import common.entity.enums.ResourceStatus;

import java.io.Serializable;

public abstract class Resource implements Serializable {
    private int resourceId;
    private ResourceStatus status;
    private int currentStationId;
    private int version;

    protected Resource(int resourceId, ResourceStatus status, int currentStationId, int version) {
        this.resourceId = resourceId;
        this.status = status;
        this.currentStationId = currentStationId;
        this.version = version;
    }

    public boolean isAvailable() {
        // TODO: return true only when the status is Available
        return false;
    }

    public int getResourceId() { return resourceId; }
    public ResourceStatus getStatus() { return status; }
    public int getCurrentStationId() { return currentStationId; }
    public int getVersion() { return version; }
}
