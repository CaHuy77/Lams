package com.lams.exception;

/**
 * Lỗi vi phạm quy tắc nghiệp vụ (ví dụ: mã phòng trùng, xóa phòng còn thiết bị).
 * Nếu có "field" thì lỗi được gắn vào đúng ô nhập trên biểu mẫu.
 */
public class BusinessException extends RuntimeException {

    private final String field;

    public BusinessException(String message) {
        super(message);
        this.field = null;
    }

    public BusinessException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
