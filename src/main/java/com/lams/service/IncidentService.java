package com.lams.service;

import com.lams.dto.ReportForm;
import com.lams.entity.Device;
import com.lams.entity.DeviceStatus;
import com.lams.entity.ErrorType;
import com.lams.entity.Incident;
import com.lams.entity.IncidentStatus;
import com.lams.entity.RepairNote;
import com.lams.entity.User;
import com.lams.repository.ErrorTypeRepository;
import com.lams.repository.IncidentRepository;
import com.lams.repository.RepairNoteRepository;
import com.lams.exception.BusinessException;
import com.lams.exception.NotFoundException;
import com.lams.util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/** Nghiệp vụ báo cáo và xử lý sự cố (UC009, UC010, UC011). */
@Service
public class IncidentService {

    public static final int PAGE_SIZE = 10;

    private final IncidentRepository incidentRepository;
    private final RepairNoteRepository repairNoteRepository;
    private final ErrorTypeRepository errorTypeRepository;
    private final QRCodeService qrCodeService;

    public IncidentService(IncidentRepository incidentRepository, RepairNoteRepository repairNoteRepository,
                           ErrorTypeRepository errorTypeRepository, QRCodeService qrCodeService) {
        this.incidentRepository = incidentRepository;
        this.repairNoteRepository = repairNoteRepository;
        this.errorTypeRepository = errorTypeRepository;
        this.qrCodeService = qrCodeService;
    }

    /** UC009: lưu báo cáo mới với trạng thái Mới. */
    @Transactional
    public Incident createFromReport(String qrToken, ReportForm form) {
        Device device = qrCodeService.findDeviceByToken(qrToken);
        if (device.getStatus() == DeviceStatus.INACTIVE) {
            throw new BusinessException("Thiết bị đã ngừng sử dụng, không nhận báo cáo");
        }
        ErrorType errorType = errorTypeRepository.findById(form.getErrorTypeId())
                .filter(ErrorType::isVisible)
                .orElseThrow(() -> new BusinessException("errorTypeId", "Loại lỗi không hợp lệ"));

        Incident incident = new Incident();
        incident.setDevice(device);
        incident.setErrorType(errorType);
        incident.setDescription(form.getDescription().trim());
        incident.setReporterName(TextUtil.blankToNull(form.getReporterName()));
        incident.setContact(TextUtil.blankToNull(form.getContact()));
        incident.setStatus(IncidentStatus.NEW);
        return incidentRepository.save(incident);
    }

    /** UC010: danh sách sự cố có lọc, mới nhất trước, 10 dòng mỗi trang. */
    public Page<Incident> search(IncidentStatus status, Long roomId, String deviceCode,
                                 LocalDate from, LocalDate to, int page) {
        LocalDateTime fromTime = (from == null) ? null : from.atStartOfDay();
        LocalDateTime toTime = (to == null) ? null : to.plusDays(1).atStartOfDay();
        return incidentRepository.search(status, roomId, deviceCode, fromTime, toTime,
                PageRequest.of(Math.max(page, 0), PAGE_SIZE));
    }

    public Incident getById(Long id) {
        return incidentRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy sự cố"));
    }

    /** UC011: tiếp nhận sự cố Mới, chuyển sang Đang xử lý. */
    @Transactional
    public void accept(Long id, User technician) {
        Incident incident = getById(id);
        if (incident.getStatus() != IncidentStatus.NEW) {
            throw new BusinessException("Sự cố đã được tiếp nhận hoặc đã xử lý");
        }
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        incident.setReceivedBy(technician);
        incident.setReceivedAt(LocalDateTime.now());
        incidentRepository.save(incident);
    }

    /** UC011: hoàn thành sự cố (Đang xử lý -> Đã hoàn thành). */
    @Transactional
    public void updateStatus(Long id, User technician, IncidentStatus newStatus) {
        Incident incident = getById(id);
        requireHandler(incident, technician);
        if (newStatus != IncidentStatus.COMPLETED || !incident.getStatus().canMoveTo(newStatus)) {
            throw new BusinessException("Chuyển trạng thái không hợp lệ");
        }
        incident.setStatus(IncidentStatus.COMPLETED);
        incident.setCompletedAt(LocalDateTime.now());
        incidentRepository.save(incident);
    }

    /** UC011: ghi chú nội dung và kết quả sửa chữa. */
    @Transactional
    public void addNote(Long id, User technician, String content) {
        Incident incident = getById(id);
        requireHandler(incident, technician);
        String text = TextUtil.blankToNull(content);
        if (text == null || text.length() > 1000) {
            throw new BusinessException("Nội dung ghi chú cần từ 1 đến 1000 ký tự");
        }
        if (incident.getStatus() == IncidentStatus.NEW) {
            throw new BusinessException("Hãy tiếp nhận sự cố trước khi ghi chú");
        }
        if (incident.getStatus() == IncidentStatus.COMPLETED) {
            throw new BusinessException("Sự cố đã hoàn thành, không thể thêm ghi chú");
        }
        RepairNote note = new RepairNote();
        note.setIncident(incident);
        note.setUser(technician);
        note.setContent(text);
        repairNoteRepository.save(note);
    }

    /** Sự cố đã có người tiếp nhận thì chỉ người đó được cập nhật trạng thái và ghi chú. */
    private void requireHandler(Incident incident, User technician) {
        User handler = incident.getReceivedBy();
        if (handler != null && !handler.getId().equals(technician.getId())) {
            throw new BusinessException("Sự cố này do " + handler.getFullName()
                    + " tiếp nhận, chỉ người đó được xử lý");
        }
    }
}
