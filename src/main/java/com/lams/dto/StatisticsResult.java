package com.lams.dto;

import java.util.List;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class StatisticsResult {

    private final List<DeviceStat> byDevice;
    private final List<StatusCount> byStatus;
    private final List<NameCount> byRoom;

    public StatisticsResult(List<DeviceStat> byDevice, List<StatusCount> byStatus, List<NameCount> byRoom) {
        this.byDevice = byDevice;
        this.byStatus = byStatus;
        this.byRoom = byRoom;
    }

    public List<DeviceStat> getByDevice() {
        return byDevice;
    }

    public List<StatusCount> getByStatus() {
        return byStatus;
    }

    public List<NameCount> getByRoom() {
        return byRoom;
    }

    /** Tổng số sự cố (dùng để tính phần trăm cho thanh biểu đồ). */
    public long getTotal() {
        long total = 0;
        for (StatusCount s : byStatus) {
            total += s.getCount();
        }
        return total;
    }
}
