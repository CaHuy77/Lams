package com.lams.controller;

import com.lams.entity.IncidentStatus;
import com.lams.exception.BusinessException;
import com.lams.service.IncidentService;
import com.lams.service.RoomService;
import com.lams.service.UserService;
import com.lams.util.TextUtil;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Xem danh sách, chi tiết sự cố (UC010) - Admin và Kỹ thuật viên.
 * Tiếp nhận, cập nhật trạng thái, ghi chú (UC011) - chỉ Kỹ thuật viên (xem SecurityConfig).
 */
@Controller
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentService incidentService;
    private final RoomService roomService;
    private final UserService userService;

    public IncidentController(IncidentService incidentService, RoomService roomService, UserService userService) {
        this.incidentService = incidentService;
        this.roomService = roomService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) IncidentStatus status,
                       @RequestParam(required = false) Long roomId,
                       @RequestParam(required = false) String deviceCode,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        if (from != null && to != null && from.isAfter(to)) {
            model.addAttribute("error", "Khoảng thời gian không hợp lệ: Từ ngày phải trước hoặc bằng Đến ngày");
            from = null;
            to = null;
        }
        Page<com.lams.entity.Incident> result = incidentService.search(status, roomId,
                TextUtil.blankToNull(deviceCode), from, to, page);
        model.addAttribute("page", result);
        model.addAttribute("rooms", roomService.findAll());
        model.addAttribute("statuses", IncidentStatus.values());
        model.addAttribute("status", status);
        model.addAttribute("roomId", roomId);
        model.addAttribute("deviceCode", deviceCode);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "incidents/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal, Model model) {
        com.lams.entity.Incident incident = incidentService.getById(id);
        model.addAttribute("incident", incident);
        // Chỉ kỹ thuật viên đã tiếp nhận sự cố mới thấy nút cập nhật và ô ghi chú
        model.addAttribute("canHandle", incident.getReceivedBy() != null
                && incident.getReceivedBy().getUsername().equals(principal.getUsername()));
        return "incidents/detail";
    }

    @PostMapping("/{id}/accept")
    public String accept(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes ra) {
        try {
            incidentService.accept(id, userService.findByUsername(principal.getUsername()));
            ra.addFlashAttribute("success", "Đã tiếp nhận sự cố");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/incidents/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam IncidentStatus status,
                               @AuthenticationPrincipal UserDetails principal, RedirectAttributes ra) {
        try {
            incidentService.updateStatus(id, userService.findByUsername(principal.getUsername()), status);
            ra.addFlashAttribute("success", "Đã cập nhật trạng thái");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/incidents/" + id;
    }

    @PostMapping("/{id}/notes")
    public String addNote(@PathVariable Long id, @RequestParam String content,
                          @AuthenticationPrincipal UserDetails principal, RedirectAttributes ra) {
        try {
            incidentService.addNote(id, userService.findByUsername(principal.getUsername()), content);
            ra.addFlashAttribute("success", "Đã lưu ghi chú");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/incidents/" + id;
    }
}
