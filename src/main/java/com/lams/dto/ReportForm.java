package com.lams.dto;

import jakarta.validation.constraints.*;

/** Dữ liệu biểu mẫu báo cáo sự cố (người gửi không cần đăng nhập). */
public class ReportForm {

    @NotNull(message = "Vui lòng chọn loại lỗi")
    private Long errorTypeId;

    @NotBlank(message = "Vui lòng mô tả sự cố")
    @Size(min = 10, max = 1000, message = "Mô tả cần từ 10 đến 1000 ký tự")
    private String description;

    @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
    private String reporterName;

    @Size(max = 100, message = "Liên hệ tối đa 100 ký tự")
    @Pattern(regexp = "^$|^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$|^[0-9+ ]{8,15}$", message = "Nhập email hoặc số điện thoại hợp lệ")
    private String contact;

    public Long getErrorTypeId() {
        return errorTypeId;
    }

    public void setErrorTypeId(Long errorTypeId) {
        this.errorTypeId = errorTypeId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }
}
