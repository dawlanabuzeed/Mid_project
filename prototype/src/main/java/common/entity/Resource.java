package common.entity;

import java.io.Serializable;

public abstract class Resource implements Serializable {
    private int resourceId;
    private ResourceStatus status;
    private int currentStationId;

    protected Resource(int resourceId, ResourceStatus status, int currentStationId) {
        this.resourceId = resourceId;
        this.status = status;
        this.currentStationId = currentStationId;
    }

    public boolean isAvailable() {
        return status == ResourceStatus.Available;
    }

    public int getResourceId() { return resourceId; }
    public ResourceStatus getStatus() { return status; }
    public int getCurrentStationId() { return currentStationId; }
}
