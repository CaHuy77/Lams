package com.lams.dto;

import java.time.LocalDateTime;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class AlertItem {

    private final String deviceCode;
    private final String deviceName;
    private final String roomName;
    private final Long incidentCount;
    private final LocalDateTime lastIncidentAt;

    public AlertItem(String deviceCode, String deviceName, String roomName, Long incidentCount, LocalDateTime lastIncidentAt) {
        this.deviceCode = deviceCode;
        this.deviceName = deviceName;
        this.roomName = roomName;
        this.incidentCount = incidentCount;
        this.lastIncidentAt = lastIncidentAt;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public String getRoomName() {
        return roomName;
    }

    public Long getIncidentCount() {
        return incidentCount;
    }

    public LocalDateTime getLastIncidentAt() {
        return lastIncidentAt;
    }
}
