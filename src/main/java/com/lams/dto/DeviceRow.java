package com.lams.dto;

import com.lams.entity.Device;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class DeviceRow {

    private final Device device;
    private final boolean qrCreated;

    public DeviceRow(Device device, boolean qrCreated) {
        this.device = device;
        this.qrCreated = qrCreated;
    }

    public Device getDevice() {
        return device;
    }

    public boolean isQrCreated() {
        return qrCreated;
    }
}
