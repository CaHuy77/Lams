package com.lams.entity;

/** Vai tro cua tai khoan dang nhap. */
public enum Role {
    ADMIN("Quản trị viên"),
    TECHNICIAN("Kỹ thuật viên");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
