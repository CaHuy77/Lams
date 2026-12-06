package com.lams.util;

/** Các hàm xử lý chữ dùng chung. */
public final class TextUtil {

    private TextUtil() {
    }

    /** Chuỗi rỗng hoặc toàn dấu cách thì trả về null (để bỏ qua điều kiện lọc / không lưu chuỗi rỗng). */
    public static String blankToNull(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }
}
