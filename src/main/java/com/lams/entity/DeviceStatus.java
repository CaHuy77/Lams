package com.lams.entity;

/** Trang thai su dung cua thiet bi. */
public enum DeviceStatus {
    ACTIVE("Hoạt động", "text-bg-success"),
    INACTIVE("Ngừng sử dụng", "text-bg-secondary");

    private final String label;
    private final String badgeClass;

    DeviceStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
