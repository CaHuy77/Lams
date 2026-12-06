package com.lams.service;

import com.lams.dto.ErrorTypeForm;
import com.lams.dto.ErrorTypeRow;
import com.lams.entity.ErrorType;
import com.lams.repository.ErrorTypeRepository;
import com.lams.repository.IncidentRepository;
import com.lams.exception.BusinessException;
import com.lams.exception.NotFoundException;
import com.lams.util.TextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ quản lý bảng loại lỗi (UC008). Loại lỗi chỉ được ẩn, không xóa. */
@Service
public class ErrorTypeService {

    private final ErrorTypeRepository errorTypeRepository;
    private final IncidentRepository incidentRepository;

    public ErrorTypeService(ErrorTypeRepository errorTypeRepository, IncidentRepository incidentRepository) {
        this.errorTypeRepository = errorTypeRepository;
        this.incidentRepository = incidentRepository;
    }

    /** Danh sách loại lỗi kèm số báo cáo đã dùng. */
    public List<ErrorTypeRow> search(String q) {
        List<ErrorTypeRow> rows = new ArrayList<>();
        for (ErrorType type : errorTypeRepository.search(q)) {
            rows.add(new ErrorTypeRow(type, incidentRepository.countByErrorTypeId(type.getId())));
        }
        return rows;
    }

    /** Các loại lỗi hiển thị trên biểu mẫu báo cáo QR. */
    public List<ErrorType> findVisible() {
        return errorTypeRepository.findByVisibleTrueOrderByName();
    }

    public ErrorType getById(Long id) {
        return errorTypeRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy loại lỗi"));
    }

    public ErrorTypeForm toForm(Long id) {
        ErrorType type = getById(id);
        ErrorTypeForm form = new ErrorTypeForm();
        form.setId(type.getId());
        form.setName(type.getName());
        form.setDescription(type.getDescription());
        form.setVisible(type.isVisible());
        return form;
    }

    @Transactional
    public void create(ErrorTypeForm form) {
        String name = form.getName().trim();
        if (errorTypeRepository.existsByName(name)) {
            throw new BusinessException("name", "Tên loại lỗi đã tồn tại");
        }
        ErrorType type = new ErrorType();
        type.setName(name);
        type.setDescription(TextUtil.blankToNull(form.getDescription()));
        type.setVisible(form.isVisible());
        errorTypeRepository.save(type);
    }

    @Transactional
    public void update(Long id, ErrorTypeForm form) {
        ErrorType type = getById(id);
        String name = form.getName().trim();
        if (errorTypeRepository.existsByNameAndIdNot(name, id)) {
            throw new BusinessException("name", "Tên loại lỗi đã tồn tại");
        }
        type.setName(name);
        type.setDescription(TextUtil.blankToNull(form.getDescription()));
        type.setVisible(form.isVisible());
        errorTypeRepository.save(type);
    }

    /** Ẩn loại lỗi (hoặc hiện lại). Báo cáo cũ vẫn giữ nguyên loại lỗi đã chọn. */
    @Transactional
    public boolean toggleVisible(Long id) {
        ErrorType type = getById(id);
        type.setVisible(!type.isVisible());
        errorTypeRepository.save(type);
        return type.isVisible();
    }
}
