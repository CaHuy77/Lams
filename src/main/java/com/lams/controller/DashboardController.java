package com.lams.controller;

import com.lams.service.AlertService;
import com.lams.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Trang Tổng quan (UC003): Quản trị viên và Kỹ thuật viên thấy giao diện khác nhau. */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final AlertService alertService;

    public DashboardController(DashboardService dashboardService, AlertService alertService) {
        this.dashboardService = dashboardService;
        this.alertService = alertService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("summary", dashboardService.getSummary());
        model.addAttribute("alerts", alertService.findAlerts());
        model.addAttribute("threshold", alertService.getThreshold());
        model.addAttribute("windowDays", alertService.getWindowDays());

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            model.addAttribute("incidents", dashboardService.recentIncidents());
            return "admin/dashboard";
        }
        model.addAttribute("incidents", dashboardService.pendingIncidents());
        return "technician/dashboard";
    }
}
