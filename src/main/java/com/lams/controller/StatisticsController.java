package com.lams.controller;

import com.lams.dto.StatisticsResult;
import com.lams.service.AlertService;
import com.lams.service.RoomService;
import com.lams.service.StatisticsService;
import java.time.LocalDate;
import java.util.ArrayList;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Thống kê và cảnh báo (UC012, UC013, UC014). */
@Controller
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final AlertService alertService;
    private final RoomService roomService;

    public StatisticsController(StatisticsService statisticsService, AlertService alertService,
                                RoomService roomService) {
        this.statisticsService = statisticsService;
        this.alertService = alertService;
        this.roomService = roomService;
    }

    /** UC012 + UC013: trang Thống kê và cảnh báo của Quản trị viên. Mặc định 30 ngày gần nhất. */
    @GetMapping("/admin/statistics")
    public String statistics(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                             @RequestParam(required = false) Long roomId, Model model) {
        if (to == null) {
            to = LocalDate.now();
        }
        if (from == null) {
            from = to.minusDays(30);
        }
        StatisticsResult result;
        if (from.isAfter(to)) {
            model.addAttribute("error", "Khoảng thời gian không hợp lệ: Từ ngày phải trước hoặc bằng Đến ngày");
            result = new StatisticsResult(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        } else {
            result = statisticsService.statistics(from, to, roomId);
        }
        model.addAttribute("result", result);
        model.addAttribute("alerts", alertService.findAlerts());
        model.addAttribute("threshold", alertService.getThreshold());
        model.addAttribute("windowDays", alertService.getWindowDays());
        model.addAttribute("rooms", roomService.findAll());
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("roomId", roomId);
        return "admin/statistics";
    }

    /** UC013: đường dẫn riêng cho cảnh báo, dùng chung trang thống kê. */
    @GetMapping("/admin/alerts")
    public String alerts() {
        return "redirect:/admin/statistics";
    }

    /** UC014: Kỹ thuật viên xem thiết bị cần chú ý. */
    @GetMapping("/technician/attention-devices")
    public String attentionDevices(Model model) {
        model.addAttribute("alerts", alertService.findAlerts());
        model.addAttribute("threshold", alertService.getThreshold());
        model.addAttribute("windowDays", alertService.getWindowDays());
        return "technician/attention";
    }
}
