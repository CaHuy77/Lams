package com.lams.exception;

/** Không tìm thấy dữ liệu (sẽ hiển thị trang 404). */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
