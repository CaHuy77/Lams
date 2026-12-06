package com.lams.controller;

import com.lams.dto.AlertItem;
import com.lams.dto.StatisticsResult;
import com.lams.entity.QRCode;
import com.lams.service.AlertService;
import com.lams.service.QRCodeService;
import com.lams.service.StatisticsService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Các endpoint theo phong cách REST: trả về dữ liệu JSON hoặc ảnh thay vì trang HTML.
 * Dùng chung Service với phần giao diện nên không viết lại nghiệp vụ.
 */
@RestController
public class ApiController {

    private final AlertService alertService;
    private final StatisticsService statisticsService;
    private final QRCodeService qrCodeService;

    public ApiController(AlertService alertService, StatisticsService statisticsService,
                         QRCodeService qrCodeService) {
        this.alertService = alertService;
        this.statisticsService = statisticsService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/api/alerts")
    public List<AlertItem> alerts() {
        return alertService.findAlerts();
    }

    @GetMapping("/api/statistics")
    public StatisticsResult statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long roomId) {
        LocalDate end = (to == null) ? LocalDate.now() : to;
        LocalDate start = (from == null) ? end.minusDays(30) : from;
        return statisticsService.statistics(start, end, roomId);
    }

    @GetMapping(value = "/api/devices/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qr(@PathVariable Long id) {
        QRCode qr = qrCodeService.getOrCreate(id);
        return qrCodeService.generatePng(qr.getQrToken());
    }
}
