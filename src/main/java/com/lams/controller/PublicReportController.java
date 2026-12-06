package com.lams.controller;

import com.lams.dto.ReportForm;
import com.lams.entity.Device;
import com.lams.entity.DeviceStatus;
import com.lams.entity.Incident;
import com.lams.exception.BusinessException;
import com.lams.exception.NotFoundException;
import com.lams.service.ErrorTypeService;
import com.lams.service.IncidentService;
import com.lams.service.QRCodeService;
import com.lams.util.FormUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Báo cáo sự cố qua mã QR (UC009) - người gửi KHÔNG cần đăng nhập.
 * Đường dẫn trong mã QR có dạng /report/{token}.
 */
@Controller
@RequestMapping("/report")
public class PublicReportController {

    private final QRCodeService qrCodeService;
    private final ErrorTypeService errorTypeService;
    private final IncidentService incidentService;

    public PublicReportController(QRCodeService qrCodeService, ErrorTypeService errorTypeService,
                                  IncidentService incidentService) {
        this.qrCodeService = qrCodeService;
        this.errorTypeService = errorTypeService;
        this.incidentService = incidentService;
    }

    /** Quét mã QR: hiện biểu mẫu kèm thông tin thiết bị. */
    @GetMapping("/{token}")
    public String showForm(@PathVariable String token, Model model, HttpServletResponse response) {
        Device device;
        try {
            device = qrCodeService.findDeviceByToken(token);
        } catch (NotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "report/invalid";
        }
        if (device.getStatus() == DeviceStatus.INACTIVE) {
            return inactive(model, response);
        }
        fillModel(model, device, token);
        model.addAttribute("form", new ReportForm());
        return "report/form";
    }

    /** Bấm "Gửi báo cáo". */
    @PostMapping("/{token}")
    public String submit(@PathVariable String token, @Valid @ModelAttribute("form") ReportForm form,
                         BindingResult result, Model model, RedirectAttributes ra, HttpServletResponse response) {
        Device device;
        try {
            device = qrCodeService.findDeviceByToken(token);
        } catch (NotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "report/invalid";
        }
        if (device.getStatus() == DeviceStatus.INACTIVE) {
            return inactive(model, response);
        }
        fillModel(model, device, token);
        if (result.hasErrors()) {
            return "report/form";   // giữ lại nội dung đã nhập, hiện lỗi cạnh từng ô
        }
        try {
            Incident incident = incidentService.createFromReport(token, form);
            ra.addFlashAttribute("reportId", incident.getId());
            ra.addFlashAttribute("deviceName", device.getCode() + " – " + device.getName());
            ra.addFlashAttribute("errorTypeName", incident.getErrorType().getName());
            ra.addFlashAttribute("sentAt", incident.getCreatedAt());
            return "redirect:/report/success";
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return "report/form";
        }
    }

    /** Trang thông báo gửi thành công (đọc dữ liệu do bước trước truyền sang). */
    @GetMapping("/success")
    public String success(Model model) {
        if (!model.containsAttribute("reportId")) {
            return "redirect:/report/invalid";
        }
        return "report/success";
    }

    @GetMapping("/invalid")
    public String invalid() {
        return "report/invalid";
    }

    private String inactive(Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("inactive", true);
        return "report/invalid";
    }

    private void fillModel(Model model, Device device, String token) {
        model.addAttribute("device", device);
        model.addAttribute("token", token);
        model.addAttribute("errorTypes", errorTypeService.findVisible());
    }
}
