package com.lams.dto;

import jakarta.validation.constraints.*;

/** Dữ liệu biểu mẫu thêm / sửa phòng máy. */
public class RoomForm {

    private Long id;

    @NotBlank(message = "Vui lòng nhập mã phòng")
    @Size(max = 20, message = "Mã phòng tối đa 20 ký tự")
    private String code;

    @NotBlank(message = "Vui lòng nhập tên phòng")
    @Size(max = 100, message = "Tên phòng tối đa 100 ký tự")
    private String name;

    @Size(max = 255, message = "Vị trí tối đa 255 ký tự")
    private String location;

    private String note;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
