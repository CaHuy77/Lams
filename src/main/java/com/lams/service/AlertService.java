package com.lams.service;

import com.lams.dto.AlertItem;
import com.lams.repository.IncidentRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Cảnh báo thiết bị thường xuyên lỗi (UC013, UC014).
 * Thiết bị có từ "threshold" sự cố trở lên trong "windowDays" ngày gần nhất thì bị cảnh báo.
 * Cảnh báo không lưu vào CSDL, được tính mỗi lần xem từ bảng sự cố.
 */
@Service
public class AlertService {

    private final IncidentRepository incidentRepository;

    @Value("${app.alert.threshold:3}")
    private int threshold;

    @Value("${app.alert.window-days:30}")
    private int windowDays;

    public AlertService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public List<AlertItem> findAlerts() {
        LocalDateTime since = LocalDateTime.now().minusDays(windowDays);
        return incidentRepository.findAlerts(since, threshold);
    }

    public int getThreshold() {
        return threshold;
    }

    public int getWindowDays() {
        return windowDays;
    }
}
