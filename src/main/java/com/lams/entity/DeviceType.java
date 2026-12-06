package com.lams.entity;

/** Loai thiet bi. */
public enum DeviceType {
    COMPUTER("Máy tính"),
    MONITOR("Màn hình"),
    PROJECTOR("Máy chiếu"),
    OTHER("Khác");

    private final String label;

    DeviceType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
