package com.lams.dto;

import com.lams.entity.ErrorType;

/** Đối tượng chỉ để chứa dữ liệu hiển thị (không phải bảng trong CSDL). */
public class ErrorTypeRow {

    private final ErrorType errorType;
    private final long usedCount;

    public ErrorTypeRow(ErrorType errorType, long usedCount) {
        this.errorType = errorType;
        this.usedCount = usedCount;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    public long getUsedCount() {
        return usedCount;
    }
}
