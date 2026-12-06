package com.lams.entity;

/** Trang thai su co: Moi -> Dang xu ly -> Da hoan thanh. */
public enum IncidentStatus {
    NEW("Mới", "text-bg-primary"),
    IN_PROGRESS("Đang xử lý", "text-bg-warning"),
    COMPLETED("Đã hoàn thành", "text-bg-success");

    private final String label;
    private final String badgeClass;

    IncidentStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    /** Quy tac chuyen trang thai: chi duoc di theo thu tu, khong lui, khong bo buoc. */
    public boolean canMoveTo(IncidentStatus next) {
        return (this == NEW && next == IN_PROGRESS)
                || (this == IN_PROGRESS && next == COMPLETED);
    }
}
