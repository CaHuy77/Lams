package com.lams.dto;

import com.lams.entity.IncidentStatus;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class StatusCount {

    private final IncidentStatus status;
    private final Long count;

    public StatusCount(IncidentStatus status, Long count) {
        this.status = status;
        this.count = count;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public Long getCount() {
        return count;
    }
}
