package com.lams.dto;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class DashboardSummary {

    private final long rooms;
    private final long devices;
    private final long newCount;
    private final long inProgress;
    private final long completed;
    private final int alerts;

    public DashboardSummary(long rooms, long devices, long newCount, long inProgress, long completed, int alerts) {
        this.rooms = rooms;
        this.devices = devices;
        this.newCount = newCount;
        this.inProgress = inProgress;
        this.completed = completed;
        this.alerts = alerts;
    }

    public long getRooms() {
        return rooms;
    }

    public long getDevices() {
        return devices;
    }

    public long getNewCount() {
        return newCount;
    }

    public long getInProgress() {
        return inProgress;
    }

    public long getCompleted() {
        return completed;
    }

    public int getAlerts() {
        return alerts;
    }
}
