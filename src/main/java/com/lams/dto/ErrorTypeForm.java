package com.lams.dto;

import jakarta.validation.constraints.*;

/** Dữ liệu biểu mẫu thêm / sửa loại lỗi. */
public class ErrorTypeForm {

    private Long id;

    @NotBlank(message = "Vui lòng nhập tên loại lỗi")
    @Size(max = 100, message = "Tên loại lỗi tối đa 100 ký tự")
    private String name;

    private String description;

    private boolean visible = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}
