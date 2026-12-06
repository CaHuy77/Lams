package com.lams.dto;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class NameCount {

    private final String name;
    private final Long count;

    public NameCount(String name, Long count) {
        this.name = name;
        this.count = count;
    }

    public String getName() {
        return name;
    }

    public Long getCount() {
        return count;
    }
}
