package com.lams.controller;

import com.lams.dto.DeviceForm;
import com.lams.entity.DeviceStatus;
import com.lams.entity.DeviceType;
import com.lams.entity.Room;
import com.lams.exception.BusinessException;
import com.lams.service.DeviceService;
import com.lams.service.RoomService;
import com.lams.util.FormUtil;
import com.lams.util.TextUtil;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản lý thiết bị (UC005) - chỉ Quản trị viên. */
@Controller
@RequestMapping("/admin/devices")
public class DeviceController {

    private static final String FORM_VIEW = "admin/devices/form";

    private final DeviceService deviceService;
    private final RoomService roomService;

    public DeviceController(DeviceService deviceService, RoomService roomService) {
        this.deviceService = deviceService;
        this.roomService = roomService;
    }

    // Ba hàm dưới được gọi trước MỌI hàm xử lý của controller này: nạp dữ liệu cho các ô chọn.
    @ModelAttribute("rooms")
    public List<Room> rooms() {
        return roomService.findAll();
    }

    @ModelAttribute("types")
    public DeviceType[] types() {
        return DeviceType.values();
    }

    @ModelAttribute("statuses")
    public DeviceStatus[] statuses() {
        return DeviceStatus.values();
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long roomId, @RequestParam(required = false) String q,
                       Model model) {
        model.addAttribute("rows", deviceService.search(roomId, TextUtil.blankToNull(q)));
        model.addAttribute("roomId", roomId);
        model.addAttribute("q", q);
        return "admin/devices/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new DeviceForm());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") DeviceForm form, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            deviceService.create(form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã thêm thiết bị");
        return "redirect:/admin/devices";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", deviceService.toForm(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") DeviceForm form,
                         BindingResult result, RedirectAttributes ra) {
        form.setId(id);
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            deviceService.update(id, form);
        } catch (BusinessException e) {
            FormUtil.addError(result, e);
            return FORM_VIEW;
        }
        ra.addFlashAttribute("success", "Đã cập nhật thiết bị");
        return "redirect:/admin/devices";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            deviceService.delete(id);
            ra.addFlashAttribute("success", "Đã xóa thiết bị");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/devices";
    }
}
