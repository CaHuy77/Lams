package com.lams.dto;

import com.lams.entity.Room;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class RoomRow {

    private final Room room;
    private final long deviceCount;

    public RoomRow(Room room, long deviceCount) {
        this.room = room;
        this.deviceCount = deviceCount;
    }

    public Room getRoom() {
        return room;
    }

    public long getDeviceCount() {
        return deviceCount;
    }
}
