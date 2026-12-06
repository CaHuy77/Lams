package com.lams.service;

import com.lams.dto.DeviceForm;
import com.lams.dto.DeviceRow;
import com.lams.entity.Device;
import com.lams.entity.DeviceStatus;
import com.lams.entity.IncidentStatus;
import com.lams.repository.DeviceRepository;
import com.lams.repository.IncidentRepository;
import com.lams.repository.QRCodeRepository;
import com.lams.exception.BusinessException;
import com.lams.exception.NotFoundException;
import com.lams.util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ quản lý thiết bị (UC005). */
@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final IncidentRepository incidentRepository;
    private final QRCodeRepository qrCodeRepository;
    private final RoomService roomService;

    public DeviceService(DeviceRepository deviceRepository, IncidentRepository incidentRepository,
                         QRCodeRepository qrCodeRepository, RoomService roomService) {
        this.deviceRepository = deviceRepository;
        this.incidentRepository = incidentRepository;
        this.qrCodeRepository = qrCodeRepository;
        this.roomService = roomService;
    }

    /** Danh sách thiết bị (lọc theo phòng, tìm theo mã/tên) kèm cờ "đã có mã QR". */
    public List<DeviceRow> search(Long roomId, String q) {
        List<DeviceRow> rows = new ArrayList<>();
        for (Device device : deviceRepository.search(roomId, q)) {
            rows.add(new DeviceRow(device, qrCodeRepository.existsByDeviceId(device.getId())));
        }
        return rows;
    }

    public Device getById(Long id) {
        return deviceRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy thiết bị"));
    }

    public DeviceForm toForm(Long id) {
        Device device = getById(id);
        DeviceForm form = new DeviceForm();
        form.setId(device.getId());
        form.setRoomId(device.getRoom().getId());
        form.setCode(device.getCode());
        form.setName(device.getName());
        form.setType(device.getType());
        form.setStatus(device.getStatus());
        form.setDescription(device.getDescription());
        return form;
    }

    @Transactional
    public void create(DeviceForm form) {
        String code = form.getCode().trim();
        if (deviceRepository.existsByCode(code)) {
            throw new BusinessException("code", "Mã thiết bị đã tồn tại");
        }
        Device device = new Device();
        device.setCode(code);
        copy(form, device);
        deviceRepository.save(device);
    }

    @Transactional
    public void update(Long id, DeviceForm form) {
        Device device = getById(id);
        String code = form.getCode().trim();
        if (deviceRepository.existsByCodeAndIdNot(code, id)) {
            throw new BusinessException("code", "Mã thiết bị đã tồn tại");
        }
        device.setCode(code);
        copy(form, device);
        deviceRepository.save(device);
    }

    /**
     * Chỉ xóa được thiết bị đã chuyển sang "Ngừng sử dụng" và không còn sự cố chưa hoàn thành.
     * Xóa thiết bị sẽ xóa luôn lịch sử sự cố và mã QR của nó.
     */
    @Transactional
    public void delete(Long id) {
        Device device = getById(id);
        if (device.getStatus() != DeviceStatus.INACTIVE) {
            throw new BusinessException("Không thể xóa thiết bị " + device.getCode()
                    + ": hãy chuyển sang trạng thái Ngừng sử dụng trước.");
        }
        if (incidentRepository.existsByDeviceIdAndStatusNot(id, IncidentStatus.COMPLETED)) {
            throw new BusinessException("Không thể xóa thiết bị " + device.getCode()
                    + ": còn sự cố chưa hoàn thành. Hãy xử lý xong các sự cố trước.");
        }
        incidentRepository.deleteByDeviceId(id);
        deviceRepository.delete(device);
    }

    private void copy(DeviceForm form, Device device) {
        device.setRoom(roomService.getById(form.getRoomId()));
        device.setName(form.getName().trim());
        device.setType(form.getType());
        device.setStatus(form.getStatus());
        device.setDescription(TextUtil.blankToNull(form.getDescription()));
    }
}
