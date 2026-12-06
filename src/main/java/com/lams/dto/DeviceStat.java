package com.lams.dto;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class DeviceStat {

    private final String deviceCode;
    private final String deviceName;
    private final String roomName;
    private final Long incidentCount;

    public DeviceStat(String deviceCode, String deviceName, String roomName, Long incidentCount) {
        this.deviceCode = deviceCode;
        this.deviceName = deviceName;
        this.roomName = roomName;
        this.incidentCount = incidentCount;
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
}
