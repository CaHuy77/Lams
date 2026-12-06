package com.lams.dto;

import jakarta.validation.constraints.*;
import com.lams.entity.DeviceStatus;
import com.lams.entity.DeviceType;

/** Dữ liệu biểu mẫu thêm / sửa thiết bị. */
public class DeviceForm {

    private Long id;

    @NotNull(message = "Vui lòng chọn phòng máy")
    private Long roomId;

    @NotBlank(message = "Vui lòng nhập mã thiết bị")
    @Size(max = 30, message = "Mã thiết bị tối đa 30 ký tự")
    private String code;

    @NotBlank(message = "Vui lòng nhập tên thiết bị")
    @Size(max = 100, message = "Tên thiết bị tối đa 100 ký tự")
    private String name;

    @NotNull(message = "Vui lòng chọn loại thiết bị")
    private DeviceType type;

    @NotNull(message = "Vui lòng chọn trạng thái")
    private DeviceStatus status = DeviceStatus.ACTIVE;

    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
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

    public DeviceType getType() {
        return type;
    }

    public void setType(DeviceType type) {
        this.type = type;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
