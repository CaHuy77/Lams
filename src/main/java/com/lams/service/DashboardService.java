package com.lams.service;

import com.lams.dto.DashboardSummary;
import com.lams.entity.Incident;
import com.lams.entity.IncidentStatus;
import com.lams.repository.DeviceRepository;
import com.lams.repository.IncidentRepository;
import com.lams.repository.RoomRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Số liệu cho trang Tổng quan (UC003). */
@Service
public class DashboardService {

    private final RoomRepository roomRepository;
    private final DeviceRepository deviceRepository;
    private final IncidentRepository incidentRepository;
    private final AlertService alertService;

    public DashboardService(RoomRepository roomRepository, DeviceRepository deviceRepository,
                            IncidentRepository incidentRepository, AlertService alertService) {
        this.roomRepository = roomRepository;
        this.deviceRepository = deviceRepository;
        this.incidentRepository = incidentRepository;
        this.alertService = alertService;
    }

    public DashboardSummary getSummary() {
        return new DashboardSummary(
                roomRepository.count(),
                deviceRepository.count(),
                incidentRepository.countByStatus(IncidentStatus.NEW),
                incidentRepository.countByStatus(IncidentStatus.IN_PROGRESS),
                incidentRepository.countByStatus(IncidentStatus.COMPLETED),
                alertService.findAlerts().size());
    }

    /** 5 sự cố mới nhất (Quản trị viên xem). */
    public List<Incident> recentIncidents() {
        return incidentRepository.findTop5ByOrderByCreatedAtDesc();
    }

    /** 5 sự cố cần xử lý (Kỹ thuật viên xem): chưa hoàn thành, sự cố Mới đứng trước. */
    public List<Incident> pendingIncidents() {
        return incidentRepository.findTop5ByStatusNotOrderByStatusAscCreatedAtDesc(IncidentStatus.COMPLETED);
    }
}
