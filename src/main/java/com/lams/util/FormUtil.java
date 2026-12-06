package com.lams.util;

import com.lams.exception.BusinessException;
import org.springframework.validation.BindingResult;

/** Hàm hỗ trợ hiển thị lỗi nghiệp vụ trên biểu mẫu. */
public final class FormUtil {

    private FormUtil() {
    }

    /** Lỗi có chỉ rõ ô nhập thì gắn vào ô đó, ngược lại hiện ở đầu biểu mẫu. */
    public static void addError(BindingResult result, BusinessException e) {
        if (e.getField() != null) {
            result.rejectValue(e.getField(), "business", e.getMessage());
        } else {
            result.reject("business", e.getMessage());
        }
    }
}
