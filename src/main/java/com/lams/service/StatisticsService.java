package com.lams.service;

import com.lams.dto.StatisticsResult;
import com.lams.repository.IncidentRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/** Thống kê sự cố theo thiết bị, trạng thái, phòng máy (UC012). */
@Service
public class StatisticsService {

    private final IncidentRepository incidentRepository;

    public StatisticsService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public StatisticsResult statistics(LocalDate from, LocalDate to, Long roomId) {
        LocalDateTime fromTime = from.atStartOfDay();
        LocalDateTime toTime = to.plusDays(1).atStartOfDay();   // tính đến hết ngày "to"
        return new StatisticsResult(
                incidentRepository.deviceCounts(fromTime, toTime, roomId),
                incidentRepository.statusCounts(fromTime, toTime, roomId),
                incidentRepository.roomCounts(fromTime, toTime, roomId));
    }
}
