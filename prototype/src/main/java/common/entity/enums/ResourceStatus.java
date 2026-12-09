package common.entity.enums;

/** Values are written exactly as stored in the Equipment.status column, so valueOf(rs.getString("status")) works. */
public enum ResourceStatus {
    Available,
    Reserved,
    OutOfService,
    Unavailable
}
